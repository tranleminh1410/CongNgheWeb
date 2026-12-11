package com.clubmanagement.activity.bo;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.dao.ActivityDAO;
import com.clubmanagement.activity.dao.RegistrationDAO;
import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.db.TransactionTemplate;

public class RegistrationBO {

    public enum RegisterResult {
        SUCCESS,
        NOT_FOUND,
        NOT_OPEN,
        NOT_STARTED,
        DEADLINE_PASSED,
        ALREADY_REGISTERED,
        FULL
    }

    public static class ActivityStats {

        private final long activeRegCount;
        private final long attendedCount;
        private final long attendanceRate;

        public ActivityStats(long activeRegCount, long attendedCount, long attendanceRate) {
            this.activeRegCount = activeRegCount;
            this.attendedCount = attendedCount;
            this.attendanceRate = attendanceRate;
        }

        public long getActiveRegCount() {
            return activeRegCount;
        }

        public long getAttendedCount() {
            return attendedCount;
        }

        public long getAttendanceRate() {
            return attendanceRate;
        }
    }

    private final RegistrationDAO registrationDAO = new RegistrationDAO();
    private final ActivityDAO activityDAO = new ActivityDAO();

    public RegisterResult register(int memberId, int activityId) throws SQLException {
        if (memberId <= 0 || activityId <= 0) {
            return RegisterResult.NOT_FOUND;
        }

        return TransactionTemplate.execute(conn -> {
            Activity activity = registrationDAO.lockActivity(conn, activityId);
            if (activity == null) {
                return RegisterResult.NOT_FOUND;
            }

            if (!Activity.STATUS_OPEN.equalsIgnoreCase(activity.getStatus())) {
                return RegisterResult.NOT_OPEN;
            }

            LocalDateTime now = LocalDateTime.now();
            if (activity.getRegistrationOpenDate() != null
                    && now.isBefore(activity.getRegistrationOpenDate())) {
                return RegisterResult.NOT_STARTED;
            }
            if (activity.getRegistrationDeadline() != null
                    && now.isAfter(activity.getRegistrationDeadline())) {
                return RegisterResult.DEADLINE_PASSED;
            }

            Registration existing = registrationDAO.findByMemberAndActivity(conn, memberId, activityId);
            if (existing != null
                    && Registration.STATUS_REGISTERED.equalsIgnoreCase(existing.getStatus())) {
                return RegisterResult.ALREADY_REGISTERED;
            }

            Integer maxParticipants = activity.getMaxParticipants();
            if (maxParticipants != null && maxParticipants > 0
                    && registrationDAO.countRegistered(conn, activityId) >= maxParticipants) {
                return RegisterResult.FULL;
            }

            registrationDAO.upsert(conn, memberId, activityId);
            return RegisterResult.SUCCESS;
        });
    }

    public BoResult cancel(int memberId, int activityId) throws SQLException {
        Activity activity = activityDAO.findById(activityId);
        if (activity == null) {
            return BoResult.error("Hoạt động không tồn tại.");
        }

        if (!Activity.STATUS_OPEN.equalsIgnoreCase(activity.getStatus())) {
            return BoResult.error("Hoạt động không còn mở nên không thể hủy đăng ký.");
        }

        if (activity.isDeadlinePassed()) {
            return BoResult.error("Đã quá hạn đăng ký nên không thể hủy.");
        }

        Registration registration = registrationDAO.findByMemberAndActivity(memberId, activityId);
        if (registration == null
                || !Registration.STATUS_REGISTERED.equalsIgnoreCase(registration.getStatus())) {
            return BoResult.error("Bạn chưa đăng ký hoạt động này.");
        }

        if (registration.isAttended()) {
            return BoResult.error("Bạn đã được điểm danh tham gia hoạt động này nên không thể hủy đăng ký.");
        }

        if (!registrationDAO.cancelRegistration(memberId, activityId)) {
            return BoResult.error("Không thể hủy đăng ký hoạt động này.");
        }

        return BoResult.ok("Đã hủy đăng ký hoạt động \"" + activity.getActivityName() + "\".");
    }

    public Set<Integer> findActiveActivityIdsByMember(int memberId) throws SQLException {
        return registrationDAO.findActiveRegisteredActivityIdsByMember(memberId);
    }

    public Registration findByMemberAndActivity(int memberId, int activityId) throws SQLException {
        return registrationDAO.findByMemberAndActivity(memberId, activityId);
    }

    public List<Registration> findByActivityId(int activityId) throws SQLException {
        return registrationDAO.findByActivityId(activityId);
    }

    public List<Registration> findByMemberId(int memberId) throws SQLException {
        return registrationDAO.findByMemberId(memberId);
    }

    public ActivityStats statsOf(List<Registration> registrations) {
        long activeRegCount = registrations.stream()
                .filter(r -> Registration.STATUS_REGISTERED.equalsIgnoreCase(r.getStatus()))
                .count();
        long attendedCount = registrations.stream()
                .filter(r -> Registration.STATUS_REGISTERED.equalsIgnoreCase(r.getStatus())
                        && r.isAttended())
                .count();
        long attendanceRate = (activeRegCount > 0)
                ? Math.round((attendedCount * 100.0) / activeRegCount)
                : 0;
        return new ActivityStats(activeRegCount, attendedCount, attendanceRate);
    }

    public BoResult markAttendance(int registrationId, int activityId, boolean attended, int adminUserId)
            throws SQLException {
        if (!registrationDAO.updateAttendance(registrationId, activityId, attended, adminUserId)) {
            return BoResult.error("Không thể cập nhật điểm danh.");
        }
        return BoResult.ok(attended
                ? "Đã xác nhận điểm danh thành viên."
                : "Đã hủy điểm danh thành viên.");
    }

    public BoResult markAllAttendance(int activityId, boolean attended, int adminUserId) throws SQLException {
        int updated = registrationDAO.updateAllAttendance(activityId, attended, adminUserId);
        if (updated <= 0) {
            return BoResult.error("Không có lượt đăng ký hợp lệ nào để cập nhật.");
        }
        return BoResult.ok(attended
                ? "Đã điểm danh tất cả (" + updated + " thành viên)."
                : "Đã đặt lại điểm danh (" + updated + " thành viên).");
    }

    public int countAllByActivityId(int activityId) throws SQLException {
        return registrationDAO.countAllByActivityId(activityId);
    }
}
