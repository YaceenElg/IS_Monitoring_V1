package com.pfe.backend.dto;

public class SessionsResponse {

    private Sessions sessions;

    public SessionsResponse() {
    }

    public SessionsResponse(Sessions sessions) {
        this.sessions = sessions;
    }

    public Sessions getSessions() {
        return sessions;
    }

    public void setSessions(Sessions sessions) {
        this.sessions = sessions;
    }

    public static class Sessions {
        private int totalActive;
        private int developer;
        private int administrator;
        private int application;

        public Sessions() {
        }

        public Sessions(int totalActive, int developer, int administrator, int application) {
            this.totalActive = totalActive;
            this.developer = developer;
            this.administrator = administrator;
            this.application = application;
        }

        public int getTotalActive() {
            return totalActive;
        }

        public void setTotalActive(int totalActive) {
            this.totalActive = totalActive;
        }

        public int getDeveloper() {
            return developer;
        }

        public void setDeveloper(int developer) {
            this.developer = developer;
        }

        public int getAdministrator() {
            return administrator;
        }

        public void setAdministrator(int administrator) {
            this.administrator = administrator;
        }

        public int getApplication() {
            return application;
        }

        public void setApplication(int application) {
            this.application = application;
        }
    }
}
