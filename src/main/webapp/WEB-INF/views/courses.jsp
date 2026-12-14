<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <title>Quản lý Khóa học — Course Hub Mini</title>
    <style>
        body { font-family: system-ui, sans-serif; background: #f8fafc; margin: 0; padding: 24px; color: #1e293b; }
        .container { max-width: 1040px; margin: 0 auto; }
        .topbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; background: #fff; padding: 14px 20px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); margin-bottom: 20px; }
        .grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 12px; }
        label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 4px; }
        input { width: 100%; padding: 8px; box-sizing: border-box; border: 1px solid #cbd5e1; border-radius: 4px; }
        .actions { margin-top: 14px; display: flex; gap: 8px; }
        button, .btn { padding: 8px 14px; border: none; border-radius: 4px; cursor: pointer; font-weight: 600; text-decoration: none; font-size: 14px; }
        .btn-primary { background: #2563eb; color: #fff; }
        .btn-secondary { background: #64748b; color: #fff; }
        .btn-danger { background: #dc2626; color: #fff; }
        .btn-edit { background: #f59e0b; color: #fff; }
        .alert-error { background: #fee2e2; color: #b91c1c; padding: 10px 14px; border-radius: 4px; margin-bottom: 14px; }
        .alert-success { background: #dcfce7; color: #15803d; padding: 10px 14px; border-radius: 4px; margin-bottom: 14px; }
        table { width: 100%; border-collapse: collapse; background: #fff; }
        th, td { padding: 10px 12px; border-bottom: 1px solid #e2e8f0; text-align: left; font-size: 14px; }
        th { background: #f1f5f9; }
        .search-bar { display: flex; gap: 8px; margin-bottom: 14px; }
        .search-bar input { max-width: 320px; }
    </style>
</head>
<body>
<div class="container">
    <div class="topbar">
        <div>
            <strong>Course Hub Mini</strong> —
            <span id="welcome-user">Xin chào, ${sessionScope.currentUser.username}</span>
        </div>
        <a id="btn-logout" class="btn btn-secondary" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
    </div>

    <c:if test="${not empty error}">
        <div id="error-msg" class="alert-error">${error}</div>
    </c:if>
    <c:if test="${not empty success}">
        <div id="success-msg" class="alert-success">${success}</div>
    </c:if>

    <div class="panel">
        <h2 style="margin-top:0;font-size:18px;">Thông tin Khóa học</h2>
        <form id="course-form" method="post" action="${pageContext.request.contextPath}/courses">
            <input type="hidden" name="action" value="save"/>
            <!-- Seeded Bug #3: đặt name="courseId" trong khi CourseServlet.doPost() đọc req.getParameter("id") -->
            <input type="hidden" id="course-id" name="courseId" value=""/>
            <div class="grid">
                <div>
                    <label for="code">Mã khóa học</label>
                    <input id="code" name="code" type="text" placeholder="CS-006" required/>
                </div>
                <div>
                    <label for="name">Tên khóa học</label>
                    <input id="name" name="name" type="text" placeholder="Playwright Java E2E" required/>
                </div>
                <div>
                    <label for="tuition">Học phí (VNĐ)</label>
                    <input id="tuition" name="tuition" type="number" step="any" required/>
                </div>
                <div>
                    <label for="slots">Số chỗ</label>
                    <input id="slots" name="slots" type="number" required/>
                </div>
                <div>
                    <label for="level">Trình độ</label>
                    <input id="level" name="level" type="text" placeholder="Intermediate" required/>
                </div>
            </div>
            <div class="actions">
                <button id="btn-save" type="submit" class="btn-primary">Lưu khóa học</button>
                <button id="btn-reset" type="button" class="btn-secondary" onclick="resetCourseForm()">Làm mới</button>
            </div>
        </form>
    </div>

    <div class="panel">
        <form id="search-form" class="search-bar" method="get" action="${pageContext.request.contextPath}/courses">
            <input id="search-input" name="keyword" type="text" value="${keyword}" placeholder="Tìm theo mã, tên khóa học hoặc trình độ..."/>
            <button id="btn-search" type="submit" class="btn-primary">Tìm kiếm</button>
        </form>

        <table id="course-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Mã khóa học</th>
                <th>Tên khóa học</th>
                <th>Học phí</th>
                <th>Số chỗ</th>
                <th>Trình độ</th>
                <th>Thao tác</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${courses}">
                <tr data-course-code="${item.code}">
                    <td>${item.id}</td>
                    <td>${item.code}</td>
                    <td>${item.name}</td>
                    <td>${item.tuition}</td>
                    <td>${item.slots}</td>
                    <td>${item.level}</td>
                    <td style="display:flex;gap:6px;">
                        <button id="btn-edit-${item.id}" type="button" class="btn-edit"
                                onclick="editCourse('${item.id}', '${item.code}', '${item.name}', '${item.tuition}', '${item.slots}', '${item.level}')">
                            Sửa
                        </button>
                        <form method="post" action="${pageContext.request.contextPath}/courses" style="margin:0;">
                            <input type="hidden" name="action" value="delete"/>
                            <input type="hidden" name="id" value="${item.id}"/>
                            <button id="btn-delete-${item.id}" type="submit" class="btn-danger">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<script>
    function editCourse(id, code, name, tuition, slots, level) {
        document.getElementById('course-id').value = id;
        document.getElementById('code').value = code;
        document.getElementById('name').value = name;
        document.getElementById('tuition').value = tuition;
        document.getElementById('slots').value = slots;
        document.getElementById('level').value = level;
    }

    function resetCourseForm() {
        document.getElementById('course-id').value = '';
        document.getElementById('course-form').reset();
    }
</script>
</body>
</html>
