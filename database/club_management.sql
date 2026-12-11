-- ============================================================
-- Cơ sở dữ liệu: `club_management` (7 bảng chuẩn)
-- Hệ thống Quản lý CLB Công tác Xã hội DUT
-- Tương thích MySQL 8.x / MariaDB 10.4+ (XAMPP)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `club_management`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `club_management`;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

-- Xóa bảng cũ theo thứ tự ngược khóa ngoại nếu import lại
DROP TABLE IF EXISTS `registrations`;
DROP TABLE IF EXISTS `posts`;
DROP TABLE IF EXISTS `activities`;
DROP TABLE IF EXISTS `memberapplications`;
DROP TABLE IF EXISTS `members`;
DROP TABLE IF EXISTS `users`;
DROP TABLE IF EXISTS `roles`;

-- --------------------------------------------------------
-- 1. Bảng `roles`
-- --------------------------------------------------------
CREATE TABLE `roles` (
  `RoleID` int(11) NOT NULL AUTO_INCREMENT,
  `RoleName` varchar(50) NOT NULL,
  `Description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`RoleID`),
  UNIQUE KEY `uq_roles_name` (`RoleName`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 2. Bảng `users`
-- --------------------------------------------------------
CREATE TABLE `users` (
  `UserID` int(11) NOT NULL AUTO_INCREMENT,
  `RoleID` int(11) NOT NULL,
  `Email` varchar(100) NOT NULL,
  `PasswordHash` varchar(100) NOT NULL,
  `Phone` varchar(15) DEFAULT NULL,
  `IsActive` tinyint(1) NOT NULL DEFAULT 1,
  `CreatedAt` datetime NOT NULL DEFAULT current_timestamp(),
  `UpdatedAt` datetime DEFAULT NULL,
  `AvatarUrl` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`UserID`),
  UNIQUE KEY `uq_users_email` (`Email`),
  KEY `idx_users_role` (`RoleID`),
  CONSTRAINT `fk_users_roles` FOREIGN KEY (`RoleID`) REFERENCES `roles` (`RoleID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 3. Bảng `members`
-- --------------------------------------------------------
CREATE TABLE `members` (
  `MemberID` int(11) NOT NULL AUTO_INCREMENT,
  `UserID` int(11) NOT NULL,
  `StudentCode` varchar(30) DEFAULT NULL,
  `FullName` varchar(100) NOT NULL,
  `ClassName` varchar(100) DEFAULT NULL,
  `Faculty` varchar(100) DEFAULT NULL,
  `Position` varchar(100) DEFAULT NULL,
  `Status` varchar(100) DEFAULT 'Active',
  `JoinDate` datetime NOT NULL DEFAULT current_timestamp(),
  `BirthDate` date DEFAULT NULL,
  `Department` varchar(100) DEFAULT NULL,
  `DisplayOrder` int(11) NOT NULL DEFAULT 0,
  `ContactEmail` varchar(200) DEFAULT NULL,
  `AvatarUrl` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`MemberID`),
  UNIQUE KEY `uq_members_user` (`UserID`),
  UNIQUE KEY `uq_members_student_code` (`StudentCode`),
  CONSTRAINT `fk_members_users` FOREIGN KEY (`UserID`) REFERENCES `users` (`UserID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 4. Bảng `memberapplications`
-- --------------------------------------------------------
CREATE TABLE `memberapplications` (
  `MemberApplicationID` int(11) NOT NULL AUTO_INCREMENT,
  `StudentCode` varchar(30) NOT NULL,
  `FullName` varchar(100) NOT NULL,
  `ClassName` varchar(100) DEFAULT NULL,
  `Faculty` varchar(100) NOT NULL,
  `BirthDate` date NOT NULL,
  `ContactEmail` varchar(200) NOT NULL,
  `Phone` varchar(15) DEFAULT NULL,
  `Note` varchar(1000) DEFAULT NULL,
  `StudentCardImageUrl` varchar(1000) DEFAULT NULL,
  `Status` varchar(20) NOT NULL DEFAULT 'Pending',
  `SubmittedAt` datetime NOT NULL DEFAULT current_timestamp(),
  `ReviewedAt` datetime DEFAULT NULL,
  `ReviewedByUserID` int(11) DEFAULT NULL,
  `ReviewNote` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`MemberApplicationID`),
  KEY `idx_applications_student_code` (`StudentCode`),
  KEY `idx_applications_contact_email` (`ContactEmail`),
  KEY `idx_applications_status_date` (`Status`,`SubmittedAt`),
  KEY `idx_applications_reviewer` (`ReviewedByUserID`),
  CONSTRAINT `fk_applications_reviewer` FOREIGN KEY (`ReviewedByUserID`) REFERENCES `users` (`UserID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 5. Bảng `activities`
-- --------------------------------------------------------
CREATE TABLE `activities` (
  `ActivityID` int(11) NOT NULL AUTO_INCREMENT,
  `ActivityName` varchar(250) NOT NULL,
  `Category` varchar(100) NOT NULL DEFAULT 'Tình nguyện cộng đồng',
  `Description` varchar(5000) DEFAULT NULL,
  `Location` varchar(200) DEFAULT NULL,
  `Status` varchar(20) NOT NULL DEFAULT 'Open',
  `time` datetime NOT NULL,
  `RegistrationOpenDate` datetime DEFAULT NULL,
  `RegistrationDeadLine` datetime DEFAULT NULL,
  `CreateAt` datetime DEFAULT current_timestamp(),
  `MaxParticipants` int(11) DEFAULT NULL,
  `CreateBy` int(11) NOT NULL,
  `CoverImageUrl` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`ActivityID`),
  KEY `idx_activities_creator` (`CreateBy`),
  KEY `idx_activities_status_time` (`Status`,`time`),
  CONSTRAINT `fk_activities_creator` FOREIGN KEY (`CreateBy`) REFERENCES `users` (`UserID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 6. Bảng `registrations`
-- --------------------------------------------------------
CREATE TABLE `registrations` (
  `RegistrationID` int(11) NOT NULL AUTO_INCREMENT,
  `MemberID` int(11) NOT NULL,
  `ActivityID` int(11) NOT NULL,
  `RegisterDate` datetime NOT NULL DEFAULT current_timestamp(),
  `Status` varchar(100) DEFAULT 'Registered',
  `IsAttended` tinyint(1) NOT NULL DEFAULT 0,
  `AttendedAt` datetime DEFAULT NULL,
  `AttendedByUserID` int(11) DEFAULT NULL,
  PRIMARY KEY (`RegistrationID`),
  UNIQUE KEY `uq_registrations_member_activity` (`MemberID`,`ActivityID`),
  KEY `idx_registrations_activity` (`ActivityID`),
  KEY `idx_registrations_attended_by` (`AttendedByUserID`),
  CONSTRAINT `fk_registrations_activity` FOREIGN KEY (`ActivityID`) REFERENCES `activities` (`ActivityID`),
  CONSTRAINT `fk_registrations_attended_by` FOREIGN KEY (`AttendedByUserID`) REFERENCES `users` (`UserID`),
  CONSTRAINT `fk_registrations_member` FOREIGN KEY (`MemberID`) REFERENCES `members` (`MemberID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 7. Bảng `posts`
-- --------------------------------------------------------
CREATE TABLE `posts` (
  `PostID` int(11) NOT NULL AUTO_INCREMENT,
  `Title` text DEFAULT NULL,
  `Content` longtext NOT NULL,
  `category` varchar(100) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Draft',
  `createdDate` datetime NOT NULL DEFAULT current_timestamp(),
  `UpdateTime` datetime DEFAULT NULL,
  `Summary` text DEFAULT NULL,
  `Tags` varchar(500) DEFAULT NULL,
  `CoverImageUrl` text DEFAULT NULL,
  `IsPinned` tinyint(1) NOT NULL DEFAULT 0,
  `ViewCount` int(11) NOT NULL DEFAULT 0,
  `ReadTime` int(11) NOT NULL DEFAULT 1,
  `CreateBy` int(11) DEFAULT NULL,
  PRIMARY KEY (`PostID`),
  KEY `idx_posts_creator` (`CreateBy`),
  KEY `idx_posts_status_date` (`status`,`createdDate`),
  CONSTRAINT `fk_posts_creator` FOREIGN KEY (`CreateBy`) REFERENCES `users` (`UserID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- DỮ LIỆU MẪU DEMO
-- ============================================================

INSERT INTO `roles` (`RoleID`, `RoleName`, `Description`) VALUES
(1, 'Admin', 'Quản trị viên hệ thống'),
(2, 'Member', 'Thành viên câu lạc bộ');

INSERT INTO `users` (`UserID`, `RoleID`, `Email`, `PasswordHash`, `Phone`, `IsActive`, `CreatedAt`) VALUES
(1, 1, 'tranleminh1410@gmail.com', '$2a$12$IYJkCJ6tGEpGHwQujA4mKeEmzitL6e6sgzvlARvx101h3zeX3Ot1i', NULL, 1, '2026-11-21 09:12:39'),
(2, 2, 'nguyenvanan.dut@gmail.com', '$2a$12$91DfOECTgw1d6LbvPLIj/.wM9u1sVSqRE01rvHYmsWTBHz7dHaifa', '0905123456', 1, '2026-11-22 08:30:00'),
(3, 2, 'tranthibinh.dut@gmail.com', '$2a$12$91DfOECTgw1d6LbvPLIj/.wM9u1sVSqRE01rvHYmsWTBHz7dHaifa', '0905234567', 1, '2026-11-22 09:00:00'),
(4, 2, 'phamminhcuong.dut@gmail.com', '$2a$12$91DfOECTgw1d6LbvPLIj/.wM9u1sVSqRE01rvHYmsWTBHz7dHaifa', '0905345678', 1, '2026-11-23 10:15:00'),
(5, 2, 'lehoangnam.dut@gmail.com', '$2a$12$91DfOECTgw1d6LbvPLIj/.wM9u1sVSqRE01rvHYmsWTBHz7dHaifa', '0905456789', 1, '2026-11-24 08:45:00'),
(6, 2, 'vothithuha.dut@gmail.com', '$2a$12$91DfOECTgw1d6LbvPLIj/.wM9u1sVSqRE01rvHYmsWTBHz7dHaifa', '0905567890', 1, '2026-11-24 14:20:00'),
(7, 2, 'dangquockhanh.dut@gmail.com', '$2a$12$91DfOECTgw1d6LbvPLIj/.wM9u1sVSqRE01rvHYmsWTBHz7dHaifa', '0905678901', 1, '2026-11-25 09:10:00'),
(8, 2, 'huynhngocmai.dut@gmail.com', '$2a$12$91DfOECTgw1d6LbvPLIj/.wM9u1sVSqRE01rvHYmsWTBHz7dHaifa', '0905789012', 1, '2026-11-25 16:00:00'),
(9, 2, 'buitrungduc.dut@gmail.com', '$2a$12$91DfOECTgw1d6LbvPLIj/.wM9u1sVSqRE01rvHYmsWTBHz7dHaifa', '0905890123', 1, '2026-11-26 11:30:00');

INSERT INTO `members` (`MemberID`, `UserID`, `StudentCode`, `FullName`, `ClassName`, `Faculty`, `Position`, `Status`, `JoinDate`, `BirthDate`, `Department`, `DisplayOrder`, `ContactEmail`) VALUES
(1, 2, '102220001', 'Nguyễn Văn An', '22T_DT1', 'Công nghệ Thông tin', 'Đội trưởng', 'Active', '2026-11-22 08:30:00', '2004-05-15', 'Ban Điều hành', 1, 'nguyenvanan.dut@gmail.com'),
(2, 3, '102220002', 'Trần Thị Bình', '22T_NH1', 'Công nghệ Thông tin', 'Trưởng ban Truyền thông', 'Active', '2026-11-22 09:00:00', '2004-08-20', 'Ban Truyền thông', 2, 'tranthibinh.dut@gmail.com'),
(3, 4, '105230015', 'Phạm Minh Cường', '23KT_XD1', 'Kiến trúc', 'Phó ban Phong trào', 'Active', '2026-11-23 10:15:00', '2005-03-10', 'Ban Phong trào', 3, 'phamminhcuong.dut@gmail.com'),
(4, 5, '106230042', 'Lê Hoàng Nam', '23D1', 'Điện', 'Trưởng ban Hậu cần', 'Active', '2026-11-24 08:45:00', '2005-11-02', 'Ban Hậu cần', 4, 'lehoangnam.dut@gmail.com'),
(5, 6, '107240019', 'Võ Thị Thu Hà', '24H2', 'Hóa', 'Thành viên', 'Active', '2026-11-24 14:20:00', '2006-04-18', 'Ban Truyền thông', 5, 'vothithuha.dut@gmail.com'),
(6, 7, '104240088', 'Đặng Quốc Khánh', '24C1', 'Cơ khí', 'Thành viên', 'Active', '2026-11-25 09:10:00', '2006-07-25', 'Ban Phong trào', 6, 'dangquockhanh.dut@gmail.com'),
(7, 8, '106240105', 'Huỳnh Ngọc Mai', '24DT1', 'Điện tử - Viễn thông', 'Thành viên', 'Active', '2026-11-25 16:00:00', '2006-01-30', 'Ban Tài chính - Đối ngoại', 7, 'huynhngocmai.dut@gmail.com'),
(8, 9, '109230064', 'Bùi Trung Đức', '23X1', 'Xây dựng Dân dụng & Công nghiệp', 'Thành viên', 'Active', '2026-11-26 11:30:00', '2005-09-14', 'Ban Hậu cần', 8, 'buitrungduc.dut@gmail.com');

INSERT INTO `memberapplications` (`MemberApplicationID`, `StudentCode`, `FullName`, `ClassName`, `Faculty`, `BirthDate`, `ContactEmail`, `Phone`, `Note`, `Status`, `SubmittedAt`, `ReviewedAt`, `ReviewedByUserID`) VALUES
(1, '102220001', 'Nguyễn Văn An', '22T_DT1', 'Công nghệ Thông tin', '2004-05-15', 'nguyenvanan.dut@gmail.com', '0905123456', 'Mong muốn đóng góp cho các hoạt động cộng đồng.', 'Approved', '2026-11-21 15:00:00', '2026-11-22 08:30:00', 1),
(2, '102240108', 'Lê Hoàng Dung', '24T_DT2', 'Công nghệ Thông tin', '2006-09-12', 'lehoangdung.dut@gmail.com', '0914555666', 'Em yêu thích hoạt động dạy học cho trẻ em vùng cao và bảo vệ môi trường.', 'Pending', '2026-11-29 14:20:00', NULL, NULL),
(3, '105250201', 'Ngô Gia Bảo', '25D2', 'Điện', '2007-02-19', 'ngogiabao.dut@gmail.com', '0915222333', 'Em có sức khỏe tốt, muốn tham gia đội hình Mùa Hè Xanh và hỗ trợ hậu cần.', 'Pending', '2026-11-30 09:15:00', NULL, NULL),
(4, '107250214', 'Trương Mỹ Linh', '25H1', 'Hóa', '2007-06-08', 'truongmylinh.dut@gmail.com', '0916333444', 'Em biết thiết kế Canva, chụp ảnh và viết bài truyền thông sự kiện.', 'Pending', '2026-12-01 10:40:00', NULL, NULL),
(5, '104230177', 'Phan Văn Tùng', '23C2', 'Cơ khí', '2005-12-03', 'phanvantung.dut@gmail.com', '0917444555', 'Đã từng tham gia hiến máu tình nguyện 3 lần tại trường.', 'Rejected', '2026-11-25 18:00:00', '2026-11-26 09:00:00', 1);

INSERT INTO `activities` (`ActivityID`, `ActivityName`, `Category`, `Description`, `Location`, `Status`, `time`, `RegistrationOpenDate`, `RegistrationDeadLine`, `CreateAt`, `MaxParticipants`, `CreateBy`, `CoverImageUrl`) VALUES
(1, 'Chiến dịch Mùa Hè Xanh DUT 2026', 'Mùa hè xanh', 'Xây dựng tuyến đường thắp sáng làng quê, dạy học hè cho thiếu nhi và hỗ trợ nông thôn mới tại Hòa Vang.', 'Xã Hòa Bắc, Huyện Hòa Vang, Đà Nẵng', 'Open', '2026-12-27 06:30:00', '2026-11-25 00:00:00', '2026-12-24 23:59:00', '2026-11-25 08:00:00', 60, 1, '/club-management/assets/images/activities/mua-he-xanh.jpg'),
(2, 'Ngày hội Hiến máu Nhân đạo – Giọt hồng Bách Khoa', 'Hiến máu nhân đạo', 'Phối hợp cùng Hội Chữ thập đỏ thành phố tổ chức hiến máu tình nguyện tại sảnh khu F.', 'Sảnh Khu F – ĐH Bách Khoa Đà Nẵng', 'Open', '2026-12-18 07:30:00', '2026-11-26 00:00:00', '2026-12-16 23:59:00', '2026-11-26 08:00:00', 80, 1, '/club-management/assets/images/activities/hien-mau-nhan-dao.jpg'),
(3, 'Chủ nhật Xanh – Làm sạch bãi biển Nguyễn Tất Thành', 'Tình nguyện cộng đồng', 'Thu gom rác thải nhựa dọc tuyến đường biển Nguyễn Tất Thành và tuyên truyền bảo vệ môi trường biển.', 'Bãi biển Nguyễn Tất Thành, Liên Chiểu, Đà Nẵng', 'Open', '2026-12-13 07:00:00', '2026-11-25 00:00:00', '2026-12-11 23:59:00', '2026-11-25 09:00:00', 40, 1, '/club-management/assets/images/activities/chu-nhat-xanh.jpg'),
(4, 'Tiếp sức Mùa thi DUT 2026', 'Tiếp sức mùa thi', 'Hỗ trợ nước uống, hướng dẫn phòng thi và trông giữ đồ miễn phí cho thí sinh và phụ huynh.', 'Điểm thi ĐH Bách Khoa Đà Nẵng', 'Completed', '2026-11-15 06:00:00', '2026-11-01 00:00:00', '2026-11-13 23:59:00', '2026-11-01 08:00:00', 35, 1, '/club-management/assets/images/activities/tiep-suc-mua-thi.jpg'),
(5, 'Đông Ấm Vùng Cao – Trao áo ấm Nam Trà My', 'Tình nguyện cộng đồng', 'Quyên góp và trao tặng 300 suất áo ấm, chăn bông, sách vở cho học sinh tiểu học vùng cao huyện Nam Trà My, Quảng Nam.', 'Huyện Nam Trà My, Tỉnh Quảng Nam', 'Open', '2026-12-29 05:30:00', '2026-11-28 00:00:00', '2026-12-26 22:00:00', '2026-11-28 08:00:00', 50, 1, '/club-management/assets/images/activities/dong-am-vung-cao.jpg'),
(6, 'Lớp học Yêu thương – Gia sư miễn phí cuối tuần', 'Tình nguyện cộng đồng', 'Giảng dạy miễn phí Toán, Tiếng Anh và tổ chức sinh hoạt kỹ năng sống cho trẻ em có hoàn cảnh khó khăn.', 'Trung tâm Bảo trợ Trẻ em Đà Nẵng', 'Open', '2026-12-20 08:00:00', '2026-11-28 00:00:00', '2026-12-19 20:00:00', '2026-11-28 10:00:00', 25, 1, '/club-management/assets/images/activities/lop-hoc-yeu-thuong.jpg'),
(7, 'Đêm nhạc Gây quỹ Tết Yêu Thương 2027', 'Tình nguyện cộng đồng', 'Tổ chức đêm nhạc acoustic gây quỹ mua quà Tết cho công nhân vệ sinh môi trường và hộ nghèo quận Liên Chiểu.', 'Hội trường Khu F – ĐH Bách Khoa Đà Nẵng', 'Closed', '2026-12-25 18:30:00', '2026-11-20 00:00:00', '2026-12-01 23:59:00', '2026-11-20 09:00:00', 45, 1, '/club-management/assets/images/backgrounds/gioithieu2.JPG');

INSERT INTO `registrations` (`RegistrationID`, `MemberID`, `ActivityID`, `RegisterDate`, `Status`, `IsAttended`, `AttendedAt`, `AttendedByUserID`) VALUES
(1, 1, 1, '2026-11-26 10:00:00', 'Registered', 0, NULL, NULL),
(2, 2, 1, '2026-11-26 11:30:00', 'Registered', 0, NULL, NULL),
(3, 4, 1, '2026-11-27 08:15:00', 'Registered', 0, NULL, NULL),
(4, 6, 1, '2026-11-28 14:00:00', 'Registered', 0, NULL, NULL),
(5, 3, 2, '2026-11-27 09:00:00', 'Registered', 0, NULL, NULL),
(6, 5, 2, '2026-11-28 10:20:00', 'Registered', 0, NULL, NULL),
(7, 7, 2, '2026-11-29 15:40:00', 'Registered', 0, NULL, NULL),
(8, 1, 3, '2026-11-27 16:00:00', 'Registered', 0, NULL, NULL),
(9, 2, 3, '2026-11-28 08:30:00', 'Registered', 0, NULL, NULL),
(10, 8, 3, '2026-11-29 11:00:00', 'Registered', 0, NULL, NULL),
(11, 5, 3, '2026-11-29 13:15:00', 'Cancelled', 0, NULL, NULL),
(12, 1, 4, '2026-11-05 09:15:00', 'Registered', 1, '2026-11-15 07:30:00', 1),
(13, 2, 4, '2026-11-06 10:00:00', 'Registered', 1, '2026-11-15 07:35:00', 1),
(14, 3, 4, '2026-11-06 14:20:00', 'Registered', 1, '2026-11-15 07:40:00', 1),
(15, 4, 4, '2026-11-07 08:50:00', 'Registered', 0, NULL, NULL),
(16, 1, 5, '2026-11-29 09:00:00', 'Registered', 0, NULL, NULL),
(17, 6, 5, '2026-11-30 10:30:00', 'Registered', 0, NULL, NULL),
(18, 5, 6, '2026-11-30 14:45:00', 'Registered', 0, NULL, NULL),
(19, 7, 6, '2026-12-01 08:10:00', 'Registered', 0, NULL, NULL);

INSERT INTO `posts` (`PostID`, `Title`, `Content`, `category`, `status`, `createdDate`, `Summary`, `Tags`, `CoverImageUrl`, `IsPinned`, `ViewCount`, `ReadTime`, `CreateBy`) VALUES
(1, 'Phát động Chiến dịch Mùa Hè Xanh DUT 2026 tại Hòa Bắc', 'Đội Công tác Xã hội DUT chính thức phát động Chiến dịch Mùa Hè Xanh 2026.\n\nCác đội hình trọng điểm gồm: Đội hình Công trình Thanh niên, Đội hình Dạy học hè cho thiếu nhi và Đội hình Truyền thông.\n\nCác tình nguyện viên nhanh tay đăng ký tại mục Chiến dịch để giữ chỗ tham gia!', 'Mùa hè xanh', 'Published', '2026-11-28 10:30:00', 'Mở cổng đăng ký tình nguyện viên cho Chiến dịch Mùa Hè Xanh 2026 tại xã Hòa Bắc.', 'mua-he-xanh,tinh-nguyen,ctxhdut', '/club-management/assets/images/activities/mua-he-xanh.jpg', 1, 128, 2, 1),
(2, 'Kêu gọi tham gia Ngày hội Hiến máu Nhân đạo – Giọt hồng Bách Khoa', 'Mỗi giọt máu cho đi – Một cuộc đời ở lại.\n\nNgày hội Hiến máu Nhân đạo sẽ diễn ra tại sảnh Khu F Trường Đại học Bách Khoa Đà Nẵng. Kính mời quý thầy cô và các bạn sinh viên đăng ký tham gia.', 'Hiến máu nhân đạo', 'Published', '2026-11-27 14:00:00', 'Lan tỏa nghĩa cử cao đẹp tại Ngày hội Hiến máu Nhân đạo – Giọt hồng Bách Khoa.', 'hien-mau,giot-hong-bach-khoa', '/club-management/assets/images/activities/hien-mau-nhan-dao.jpg', 0, 94, 1, 1),
(3, 'Tổng kết Tiếp sức Mùa thi DUT 2026', 'Hơn 35 tình nguyện viên đã đồng hành cùng thí sinh trong suốt kỳ thi với hơn 1.200 chai nước và suất hỗ trợ miễn phí.', 'Tiếp sức mùa thi', 'Published', '2026-11-16 16:00:00', 'Ghi nhận tinh thần xung kích của đội hình Tiếp sức Mùa thi DUT 2026.', 'tiep-suc-mua-thi,bach-khoa', '/club-management/assets/images/activities/tiep-suc-mua-thi.jpg', 0, 79, 1, 1),
(4, 'Chủ nhật Xanh: Hơn 40 sinh viên DUT chung tay làm sạch bờ biển Nguyễn Tất Thành', 'Sáng Chủ nhật vừa qua, đội hình tình nguyện viên CTXH DUT đã ra quân thu gom hơn 150 kg rác thải nhựa dọc bãi biển Nguyễn Tất Thành và tuyên truyền hạn chế túi nilon tới người dân.\n\nChiến dịch tiếp theo sẽ diễn ra vào ngày 13/12/2026, rất mong tiếp tục nhận được sự đồng hành của các bạn sinh viên.', 'Tình nguyện cộng đồng', 'Published', '2026-11-29 08:45:00', 'Hơn 150 kg rác thải nhựa được thu gom trong đợt ra quân Chủ nhật Xanh tại bãi biển Nguyễn Tất Thành.', 'chu-nhat-xanh,moi-truong,lien-chieu', '/club-management/assets/images/activities/chu-nhat-xanh.jpg', 0, 65, 2, 1),
(5, 'Gương sáng tình nguyện: Hành trình 3 năm gắn bó cùng Lớp học Yêu thương', 'Từ những buổi tối cuối tuần giản dị tại Trung tâm Bảo trợ Trẻ em Đà Nẵng, các tình nguyện viên Bách Khoa đã mang đến không chỉ kiến thức Toán, Tiếng Anh mà còn cả niềm vui và động lực vươn lên cho hàng chục em nhỏ.', 'Gương sáng', 'Published', '2026-11-30 11:20:00', 'Câu chuyện truyền cảm hứng từ đội hình gia sư miễn phí cuối tuần của Đội CTXH DUT.', 'guong-sang,lop-hoc-yeu-thuong,dut', '/club-management/assets/images/activities/lop-hoc-yeu-thuong.jpg', 0, 53, 2, 1),
(6, 'Phát động quyên góp Đông Ấm Vùng Cao – Hướng về Nam Trà My', 'Ban Điều hành phát động đợt quyên góp áo ấm, vở trắng và dụng cụ học tập gửi tặng học sinh tiểu học huyện Nam Trà My. Điểm tiếp nhận đặt tại sảnh Khu A từ 08h00 đến 17h00 hằng ngày.', 'Thông báo', 'Published', '2026-12-01 09:00:00', 'Thông báo thời gian và địa điểm tiếp nhận quyên góp cho chiến dịch Đông Ấm Vùng Cao 2026.', 'dong-am,quyen-gop,nam-tra-my', '/club-management/assets/images/activities/dong-am-vung-cao.jpg', 0, 47, 1, 1),
(7, 'Kế hoạch tuyển Tình nguyện viên đợt 2 (Bản nháp)', 'Nội dung dự thảo kế hoạch tuyển tình nguyện viên cho các ban Truyền thông, Phong trào và Hậu cần.', 'Thông báo', 'Draft', '2026-11-29 20:00:00', 'Dự thảo kế hoạch tuyển tình nguyện viên đợt 2.', 'tuyen-tinh-nguyen-vien', '/club-management/assets/images/backgrounds/gioithieu2.JPG', 0, 0, 1, 1);

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
