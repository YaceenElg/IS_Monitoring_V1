# Traffic generator for IS monitoring (PowerShell)
#
# What it does:
# - Creates sessions + flow stats by calling /execute-service concurrently
# - Polls all monitoring endpoints so Grafana/Infinity can observe fresh values
#
# Usage (PowerShell):
#   .\traffic-monitoring.ps1
#
# Optional parameters (via param block):
#   -BaseUrl http://localhost:8080/rest/wm/root
#   -DurationSeconds 90
#   -FlowWorkers 8
#   -FlowIntervalMs 120
#   -PollIntervalMs 1200

param(
  [string]$BaseUrl = "http://localhost:8080/rest/wm/root",
  [int]$DurationSeconds = 90,
  [int]$FlowWorkers = 8,
  [int]$FlowIntervalMs = 120,
  [int]$PollIntervalMs = 1200,
  [int]$JdbcWorkers = 6,
  [int]$JdbcIntervalMs = 80
)

$ErrorActionPreference = "SilentlyContinue"

function Invoke-Safe {
  param(
    [Parameter(Mandatory=$true)][string]$Url,
    [string]$Method = "GET"
  )
  try {
    # Avoid dumping large bodies; just ensure request succeeds
    Invoke-RestMethod -Method $Method -Uri $Url -TimeoutSec 5 | Out-Null
  } catch {
    # ignore failures (backend might restart / race conditions)
  }
}

function NowIso {
  (Get-Date).ToString("o")
}

$endTs = [DateTime]::UtcNow.AddSeconds($DurationSeconds)
Write-Host ("{0} Starting monitoring traffic for {1}s" -f (NowIso), $DurationSeconds)
Write-Host ("{0} BaseUrl={1}" -f (NowIso), $BaseUrl)
Write-Host ("{0} FlowWorkers={1}, FlowIntervalMs={2}, JdbcWorkers={3}, JdbcIntervalMs={4}, PollIntervalMs={5}" -f (NowIso), $FlowWorkers, $FlowIntervalMs, $JdbcWorkers, $JdbcIntervalMs, $PollIntervalMs)

$workerJobs = @()
for ($w = 1; $w -le $FlowWorkers; $w++) {
  $job = Start-Job -Name ("traffic-worker-{0}" -f $w) -ScriptBlock {
    param($BaseUrl, $endTs, $FlowIntervalMs)
    $ErrorActionPreference = "SilentlyContinue"

    function Invoke-Safe {
      param([string]$Url, [string]$Method = "GET")
      try {
        Invoke-RestMethod -Method $Method -Uri $Url -TimeoutSec 5 | Out-Null
      } catch { }
    }

    while ([DateTime]::UtcNow -lt $endTs) {
      Invoke-Safe -Url ("{0}/execute-service" -f $BaseUrl)
      if ($FlowIntervalMs -gt 0) {
        Start-Sleep -Milliseconds $FlowIntervalMs
      } else {
        Start-Sleep -Milliseconds 1
      }
    }
  } -ArgumentList $BaseUrl, $endTs, $FlowIntervalMs

  $workerJobs += $job
}

# JDBC burst workers (to make Hikari activeConnections move)
$jdbcJobs = @()
for ($j = 1; $j -le $JdbcWorkers; $j++) {
  $job = Start-Job -Name ("jdbc-worker-{0}" -f $j) -ScriptBlock {
    param($BaseUrl, $endTs, $JdbcIntervalMs)
    $ErrorActionPreference = "SilentlyContinue"

    while ([DateTime]::UtcNow -lt $endTs) {
      try {
        Invoke-RestMethod -Method GET -Uri ("{0}/resources/jdbc" -f $BaseUrl) -TimeoutSec 5 | Out-Null
      } catch { }

      if ($JdbcIntervalMs -gt 0) {
        Start-Sleep -Milliseconds $JdbcIntervalMs
      }
    }
  } -ArgumentList $BaseUrl, $endTs, $JdbcIntervalMs

  $jdbcJobs += $job
}

while ([DateTime]::UtcNow -lt $endTs) {
  # Read endpoints (touch everything)
  Invoke-Safe -Url ("{0}/health-overview" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/server-info/memory" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/server-info/cpu" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/server-info/threads" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/server-info/http" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/server-info/sessions" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/resources/jdbc" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/resources/cache" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/resources/scheduler" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/triggers" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/packages" -f $BaseUrl)
  Invoke-Safe -Url ("{0}/flow-stats" -f $BaseUrl)

  if ($PollIntervalMs -gt 0) {
    Start-Sleep -Milliseconds $PollIntervalMs
  } else {
    Start-Sleep -Milliseconds 100
  }
}

Write-Host ("{0} Stopping workers..." -f (NowIso))
foreach ($job in ($workerJobs + $jdbcJobs)) {
  try { Stop-Job -Job $job -Force | Out-Null } catch { }
  try { Remove-Job -Job $job -Force -ErrorAction SilentlyContinue | Out-Null } catch { }
}

Write-Host ("{0} Traffic generation completed." -f (NowIso))

