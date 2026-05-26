package com.pfe.backend.service;

import com.pfe.backend.dto.PackagesResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PackageRegistryService {

    private static final List<PackagesResponse.PackageEntry> BANK_PACKAGES = List.of(
            new PackagesResponse.PackageEntry("WmRoot", "LOADED"),
            new PackagesResponse.PackageEntry("WmPublic", "LOADED"),
            new PackagesResponse.PackageEntry("BAM_AlBarid_Transferts", "LOADED"),
            new PackagesResponse.PackageEntry("BAM_AlBarid_ClientAPI", "LOADED")
    );

    public PackagesResponse listPackages() {
        return new PackagesResponse(BANK_PACKAGES);
    }

    public PackagesResponse getAllPackages() {
        return listPackages();
    }
}
