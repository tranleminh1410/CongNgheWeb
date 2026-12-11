package com.clubmanagement.common.bo;

import java.sql.SQLException;

import com.clubmanagement.common.dao.DashboardDAO;

public class DashboardBO {

    public static class Summary {

        private final int totalMembers;
        private final int activeMembers;
        private final int pendingApplications;
        private final int openActivities;
        private final int totalPosts;

        public Summary(int totalMembers, int activeMembers, int pendingApplications,
                int openActivities, int totalPosts) {
            this.totalMembers = totalMembers;
            this.activeMembers = activeMembers;
            this.pendingApplications = pendingApplications;
            this.openActivities = openActivities;
            this.totalPosts = totalPosts;
        }

        public int getTotalMembers() {
            return totalMembers;
        }

        public int getActiveMembers() {
            return activeMembers;
        }

        public int getPendingApplications() {
            return pendingApplications;
        }

        public int getOpenActivities() {
            return openActivities;
        }

        public int getTotalPosts() {
            return totalPosts;
        }
    }

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    public Summary getSummary() throws SQLException {
        return new Summary(
                dashboardDAO.countTotalMembers(),
                dashboardDAO.countActiveMembers(),
                dashboardDAO.countPendingApplications(),
                dashboardDAO.countOpenActivities(),
                dashboardDAO.countTotalPosts());
    }
}
