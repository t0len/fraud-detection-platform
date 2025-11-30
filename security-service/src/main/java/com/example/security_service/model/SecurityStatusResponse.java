package com.example.security_service.model;

public class SecurityStatusResponse {

    private IpStatus ipStatus;
    private UserStatus userStatus;

    public SecurityStatusResponse() {
    }

    public SecurityStatusResponse(IpStatus ipStatus, UserStatus userStatus) {
        this.ipStatus = ipStatus;
        this.userStatus = userStatus;
    }

    public IpStatus getIpStatus() {
        return ipStatus;
    }

    public void setIpStatus(IpStatus ipStatus) {
        this.ipStatus = ipStatus;
    }

    public UserStatus getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(UserStatus userStatus) {
        this.userStatus = userStatus;
    }

    // --- вложенные классы ---

    public static class IpStatus {
        private String ip;
        private boolean suspicious;
        private boolean blocked;
        private Long failedAttempts; // может быть null, если нет данных

        public IpStatus() {
        }

        public IpStatus(String ip, boolean suspicious, boolean blocked, Long failedAttempts) {
            this.ip = ip;
            this.suspicious = suspicious;
            this.blocked = blocked;
            this.failedAttempts = failedAttempts;
        }

        public String getIp() {
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
        }

        public boolean isSuspicious() {
            return suspicious;
        }

        public void setSuspicious(boolean suspicious) {
            this.suspicious = suspicious;
        }

        public boolean isBlocked() {
            return blocked;
        }

        public void setBlocked(boolean blocked) {
            this.blocked = blocked;
        }

        public Long getFailedAttempts() {
            return failedAttempts;
        }

        public void setFailedAttempts(Long failedAttempts) {
            this.failedAttempts = failedAttempts;
        }
    }

    public static class UserStatus {
        private String userId;
        private boolean suspicious;
        private boolean blocked;
        private Long failedAttempts;

        public UserStatus() {
        }

        public UserStatus(String userId, boolean suspicious, boolean blocked, Long failedAttempts) {
            this.userId = userId;
            this.suspicious = suspicious;
            this.blocked = blocked;
            this.failedAttempts = failedAttempts;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public boolean isSuspicious() {
            return suspicious;
        }

        public void setSuspicious(boolean suspicious) {
            this.suspicious = suspicious;
        }

        public boolean isBlocked() {
            return blocked;
        }

        public void setBlocked(boolean blocked) {
            this.blocked = blocked;
        }

        public Long getFailedAttempts() {
            return failedAttempts;
        }

        public void setFailedAttempts(Long failedAttempts) {
            this.failedAttempts = failedAttempts;
        }
    }
}
