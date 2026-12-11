<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<option value="">-- Chọn khoa --</option>
<option value="Công nghệ Thông tin" ${selectedFacultyOption == 'Công nghệ Thông tin' ? 'selected' : ''}>Công nghệ Thông tin</option>
<option value="Cơ khí" ${selectedFacultyOption == 'Cơ khí' ? 'selected' : ''}>Cơ khí</option>
<option value="Cơ khí Giao thông và Năng lượng" ${selectedFacultyOption == 'Cơ khí Giao thông và Năng lượng' ? 'selected' : ''}>Cơ khí Giao thông và Năng lượng</option>
<option value="Điện" ${selectedFacultyOption == 'Điện' ? 'selected' : ''}>Điện</option>
<option value="Điện tử và Trí tuệ nhân tạo" ${selectedFacultyOption == 'Điện tử và Trí tuệ nhân tạo' ? 'selected' : ''}>Điện tử và Trí tuệ nhân tạo</option>
<option value="Hóa, Môi trường và Khoa học sự sống" ${selectedFacultyOption == 'Hóa, Môi trường và Khoa học sự sống' ? 'selected' : ''}>Hóa, Môi trường và Khoa học sự sống</option>
<option value="Kiến trúc" ${selectedFacultyOption == 'Kiến trúc' ? 'selected' : ''}>Kiến trúc</option>
<option value="Quản lý Dự án và Công nghiệp" ${selectedFacultyOption == 'Quản lý Dự án và Công nghiệp' ? 'selected' : ''}>Quản lý Dự án và Công nghiệp</option>
<option value="Xây dựng" ${selectedFacultyOption == 'Xây dựng' ? 'selected' : ''}>Xây dựng</option>
<c:if test="${not empty selectedFacultyOption
  and selectedFacultyOption != 'Công nghệ Thông tin'
  and selectedFacultyOption != 'Cơ khí'
  and selectedFacultyOption != 'Cơ khí Giao thông và Năng lượng'
  and selectedFacultyOption != 'Điện'
  and selectedFacultyOption != 'Điện tử và Trí tuệ nhân tạo'
  and selectedFacultyOption != 'Hóa, Môi trường và Khoa học sự sống'
  and selectedFacultyOption != 'Kiến trúc'
  and selectedFacultyOption != 'Quản lý Dự án và Công nghiệp'
  and selectedFacultyOption != 'Xây dựng'}">
  <option value="<c:out value='${selectedFacultyOption}' />" selected><c:out value="${selectedFacultyOption}" /></option>
</c:if>
