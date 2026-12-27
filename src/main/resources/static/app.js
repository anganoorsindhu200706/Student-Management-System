const $ = (selector) => document.querySelector(selector);

// ---------------- API ----------------

async function api(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options.headers
    }
  });

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || `Request failed (${response.status})`);
  }

  if (response.status === 204) return null;

  return response.json();
}

// ---------------- COMMON ----------------

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, char => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;"
  })[char]);
}

function showToast(message) {
  const toast = $("#toast");

  if (!toast) {
    alert(message);
    return;
  }

  toast.textContent = message;
  toast.classList.remove("hidden");

  setTimeout(() => toast.classList.add("hidden"), 3000);
}

let currentRole = "admin";
let students = [];
let courses = [];
let clubs = [];
let currentStudent = null;

// ---------------- NAVIGATION ----------------

function showView(viewName) {
  document.querySelectorAll(".view").forEach(view => {
    view.classList.add("hidden");
  });

  const selectedView = $(`#${viewName}-view`);

  if (selectedView) {
    selectedView.classList.remove("hidden");
  }

  const titles = {
    dashboard: "Dashboard",
    students: "Students",
    courses: "Courses",
    clubs: "Clubs",
    "student-dashboard": "My Dashboard",
    "student-courses": "Available Courses",
    "student-profile": "My Profile"
  };

  if ($("#page-title")) {
    $("#page-title").textContent = titles[viewName] || "Dashboard";
  }
}

// ---------------- ADMIN DASHBOARD ----------------

async function loadDashboard() {
  try {
    const [studentData, courseData, clubData] = await Promise.all([
      api("/api/students?page=0&size=100"),
      api("/api/courses"),
      api("/api/clubs")
    ]);

    const studentList = studentData.content || studentData;

    if ($("#student-count")) {
      $("#student-count").textContent =
        studentData.totalElements ?? studentList.length;
    }

    if ($("#course-count")) {
      $("#course-count").textContent = courseData.length;
    }

    if ($("#club-count")) {
      $("#club-count").textContent = clubData.length;
    }

  } catch (error) {
    console.error("Dashboard error:", error);
    showToast(error.message);
  }
}

// ---------------- STUDENTS ----------------

async function loadStudents(search = "") {
  try {
    const data = await api(
      `/api/students?page=0&size=100&name=${encodeURIComponent(search)}`
    );

    students = data.content || data;

    const studentList = $("#student-list");

    if (!studentList) return;

    if (students.length === 0) {
      studentList.innerHTML = "<p class='empty'>No students found.</p>";
      return;
    }

    studentList.innerHTML = `
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Address</th>
            <th>Phone</th>
            <th>Action</th>
          </tr>
        </thead>

        <tbody>
          ${students.map(student => `
            <tr>
              <td>${escapeHtml(student.id)}</td>
              <td>${escapeHtml(student.name)}</td>
              <td>${escapeHtml(student.email)}</td>
              <td>${escapeHtml(student.profileAddress || "-")}</td>
              <td>${escapeHtml(student.profilePhone || "-")}</td>
              <td>
                <button
                  type="button"
                  class="delete-student-button"
                  data-id="${escapeHtml(student.id)}">
                  Delete
                </button>
              </td>
            </tr>
          `).join("")}
        </tbody>
      </table>
    `;

  } catch (error) {
    console.error("Students error:", error);
    showToast(error.message);
  }
}

// Add Student Dialog

$("#add-student-button")?.addEventListener("click", () => {
  $("#student-dialog").showModal();
});

// Create Student

$("#student-form")?.addEventListener("submit", async event => {
  event.preventDefault();

  const form = event.currentTarget;

  const name = form.elements.name.value.trim();
  const email = form.elements.email.value.trim();
  const address = form.elements.address.value.trim();
  const phoneNumber = form.elements.phone.value.trim();

  if (!name || !email) {
    showToast("Enter student name and email");
    return;
  }

  try {
    const savedStudent = await api("/api/students", {
      method: "POST",
      body: JSON.stringify({ name, email })
    });

    if (address || phoneNumber) {
      await api(`/api/students/${savedStudent.id}/profile`, {
        method: "PUT",
        body: JSON.stringify({ address, phoneNumber })
      });
    }

    form.reset();
    $("#student-dialog").close();

    await loadStudents();
    await loadDashboard();

    showToast("Student added successfully");

  } catch (error) {
    console.error(error);
    showToast(error.message);
  }
});

// Search Students

$("#student-search")?.addEventListener("input", event => {
  loadStudents(event.target.value.trim());
});

// Delete Student

document.addEventListener("click", async event => {
  const button = event.target.closest(".delete-student-button");

  if (!button) return;

  const id = button.dataset.id;

  if (!confirm("Are you sure you want to delete this student?")) {
    return;
  }

  try {
    await api(`/api/students/${id}`, {
      method: "DELETE"
    });

    await loadStudents($("#student-search")?.value.trim() || "");
    await loadDashboard();

    showToast("Student deleted successfully");

  } catch (error) {
    console.error("Delete student error:", error);
    showToast(error.message);
  }
});

// ---------------- COURSES ----------------

async function loadCourses() {
  try {
    courses = await api("/api/courses");

    const courseList = $("#course-list");

    if (!courseList) return;

    if (courses.length === 0) {
      courseList.innerHTML = "<p class='empty'>No courses available.</p>";
      return;
    }

    courseList.innerHTML = courses.map(course => `
      <div class="card">
        <h3>${escapeHtml(course.title)}</h3>
        <p>Fee: ${escapeHtml(course.fee)}</p>

        <button
          type="button"
          class="delete-course-button"
          data-id="${escapeHtml(course.id)}">
          Delete
        </button>
      </div>
    `).join("");

  } catch (error) {
    console.error("Courses error:", error);
    showToast(error.message);
  }
}

// Add Course Dialog

$("#add-course-button")?.addEventListener("click", () => {
  $("#course-dialog").showModal();
});

// Create Course

$("#course-form")?.addEventListener("submit", async event => {
  event.preventDefault();

  const form = event.currentTarget;

  const title = form.elements.title.value.trim();
  const fee = Number(form.elements.fee.value);

  if (!title || !Number.isFinite(fee) || fee < 0) {
    showToast("Enter valid course details");
    return;
  }

  try {
    await api("/api/courses", {
      method: "POST",
      body: JSON.stringify({ title, fee })
    });

    form.reset();
    $("#course-dialog").close();

    await loadCourses();
    await loadDashboard();

    showToast("Course added successfully");

  } catch (error) {
    console.error(error);
    showToast(error.message);
  }
});

// Delete Course

document.addEventListener("click", async event => {
  const button = event.target.closest(".delete-course-button");

  if (!button) return;

  const id = button.dataset.id;

  if (!confirm("Are you sure you want to delete this course?")) {
    return;
  }

  try {
    await api(`/api/courses/${id}`, {
      method: "DELETE"
    });

    await loadCourses();
    await loadDashboard();

    showToast("Course deleted successfully");

  } catch (error) {
    console.error(error);
    showToast(error.message);
  }
});

// ---------------- CLUBS ----------------

async function loadClubs() {
  try {
    const [clubData, studentData] = await Promise.all([
      api("/api/clubs"),
      api("/api/students?page=0&size=100")
    ]);

    clubs = clubData;
    students = studentData.content || studentData;

    const clubList = $("#club-list");

    if (!clubList) return;

    if (clubs.length === 0) {
      clubList.innerHTML = "<p class='empty'>No clubs available.</p>";
      return;
    }

    clubList.innerHTML = clubs.map(club => `
      <div class="card club-card">

        <h3>${escapeHtml(club.name)}</h3>

        <p>
          Members:
          <strong>${escapeHtml(club.memberCount ?? 0)}</strong>
        </p>

        <div class="club-member-controls">

          <label for="club-student-${club.id}">
            Select Student
          </label>

          <select
            id="club-student-${club.id}"
            class="club-student-select">

            <option value="">Choose a student</option>

            ${students.map(student => `
              <option value="${escapeHtml(student.id)}">
                ${escapeHtml(student.name)}
              </option>
            `).join("")}

          </select>

          <button
            type="button"
            class="add-club-member-button"
            data-club-id="${escapeHtml(club.id)}">
            Add Student
          </button>

        </div>

        <button
          type="button"
          class="delete-club-button"
          data-club-id="${escapeHtml(club.id)}">
          Delete Club
        </button>

      </div>
    `).join("");

  } catch (error) {
    console.error("Clubs error:", error);
    showToast(error.message);
  }
}

// Create Club

$("#add-club-button")?.addEventListener("click", async event => {
  event.preventDefault();

  const name = $("#club-name").value.trim();

  if (!name) {
    showToast("Enter club name");
    return;
  }

  const button = $("#add-club-button");
  button.disabled = true;

  try {
    await api("/api/clubs", {
      method: "POST",
      body: JSON.stringify({ name })
    });

    $("#club-name").value = "";

    await loadClubs();
    await loadDashboard();

    showToast("Club created successfully");

  } catch (error) {
    console.error(error);
    showToast(error.message);

  } finally {
    button.disabled = false;
  }
});

// Add Student to Club

document.addEventListener("click", async event => {
  const button = event.target.closest(".add-club-member-button");

  if (!button) return;

  const clubId = button.dataset.clubId;
  const select = document.getElementById(`club-student-${clubId}`);
  const studentId = select?.value;

  if (!studentId) {
    showToast("Please select a student");
    return;
  }

  button.disabled = true;

  try {
    await api(`/api/clubs/${clubId}/students/${studentId}`, {
      method: "POST"
    });

    await loadClubs();
    await loadDashboard();

    showToast("Student added to club successfully");

  } catch (error) {
    console.error("Add club member error:", error);
    showToast(error.message);

  } finally {
    button.disabled = false;
  }
});

// Delete Club

document.addEventListener("click", async event => {
  const button = event.target.closest(".delete-club-button");

  if (!button) return;

  const clubId = button.dataset.clubId;

  if (!confirm("Are you sure you want to delete this club?")) {
    return;
  }

  button.disabled = true;

  try {
    await api(`/api/clubs/${clubId}`, {
      method: "DELETE"
    });

    await loadClubs();
    await loadDashboard();

    showToast("Club deleted successfully");

  } catch (error) {
    console.error("Delete club error:", error);
    showToast(error.message);

  } finally {
    button.disabled = false;
  }
});

// ---------------- STUDENT DASHBOARD ----------------

async function loadStudentDashboard() {
  if (!currentStudent) return;

  const dashboard = $("#student-dashboard-view");

  if (!dashboard) return;

  const enrolledList = $("#student-enrollments");
  const availableCourseCount = $("#available-course-count");
  const enrolledCourseCount = $("#student-course-count");
  const clubList = $("#student-club-list");

  if (enrolledList) {
    enrolledList.innerHTML = "<p>Loading enrolled courses...</p>";
  }

  if (clubList) {
    clubList.innerHTML = "<p>Loading clubs...</p>";
  }

  try {
    // Load Courses

    const courseData = await api("/api/courses");

    courses = courseData;

    if (availableCourseCount) {
      availableCourseCount.textContent = courseData.length;
    }

    // Load Enrolled Courses

    const enrollmentData = await api(
      `/api/enrollments/student/${currentStudent.id}`
    );

    const enrollmentList = Array.isArray(enrollmentData)
      ? enrollmentData
      : (enrollmentData.content || []);

    if (enrolledCourseCount) {
      enrolledCourseCount.textContent = enrollmentList.length;
    }

    if (enrolledList) {
      if (enrollmentList.length === 0) {
        enrolledList.innerHTML = `
          <p class="empty">
            You have not enrolled in any courses yet.
          </p>
        `;
      } else {
        enrolledList.innerHTML = enrollmentList.map(enrollment => {
          const course = courseData.find(
            item => Number(item.id) === Number(enrollment.courseId)
          );

          const courseTitle =
            course?.title || `Course #${enrollment.courseId}`;

          return `
            <div class="card enrolled-course-card">
              <h3>${escapeHtml(courseTitle)}</h3>

              <p>
                Enrolled on:
                ${escapeHtml(enrollment.enrolledOn || "-")}
              </p>

              <p>
                Grade:
                ${escapeHtml(enrollment.grade || "Not graded")}
              </p>
            </div>
          `;
        }).join("");
      }
    }

    // Load Clubs

    const clubData = await api("/api/clubs");

    clubs = clubData;

    if (clubList) {
      if (!clubData || clubData.length === 0) {
        clubList.innerHTML = `
          <p class="empty">No clubs available.</p>
        `;
      } else {
        clubList.innerHTML = clubData.map(club => `
          <div class="card club-card">

            <h3>${escapeHtml(club.name)}</h3>

            <p>
              Members:
              <strong>${escapeHtml(club.memberCount ?? 0)}</strong>
            </p>

            <button
              type="button"
              class="student-join-club-button"
              data-club-id="${escapeHtml(club.id)}">
              Join Club
            </button>

          </div>
        `).join("");
      }
    }

    // Student Name

    const welcomeName = dashboard.querySelector("#student-welcome-name");

    if (welcomeName) {
      welcomeName.textContent = currentStudent.name;
    }

  } catch (error) {
    console.error("Student dashboard error:", error);
    showToast(error.message);

    if (clubList) {
      clubList.innerHTML = `
        <p class="empty">Unable to load clubs.</p>
      `;
    }
  }
}

// ---------------- STUDENT JOIN CLUB ----------------

document.addEventListener("click", async event => {
  const button = event.target.closest(".student-join-club-button");

  if (!button) return;

  if (!currentStudent) {
    showToast("Please login as a student");
    return;
  }

  const clubId = button.dataset.clubId;
  const studentId = currentStudent.id;

  button.disabled = true;

  try {
    await api(`/api/clubs/${clubId}/students/${studentId}`, {
      method: "POST"
    });

    await loadStudentDashboard();

    showToast("You joined the club successfully");

  } catch (error) {
    console.error("Join club error:", error);
    showToast(error.message);

  } finally {
    button.disabled = false;
  }
});

// ---------------- STUDENT AVAILABLE COURSES ----------------

async function loadStudentCourses() {
  if (!currentStudent) {
    showToast("Please login as a student");
    return;
  }

  try {
    const [courseData, enrollmentData] = await Promise.all([
      api("/api/courses"),
      api(`/api/enrollments/student/${currentStudent.id}`)
    ]);

    courses = courseData;

    const enrollmentList = Array.isArray(enrollmentData)
      ? enrollmentData
      : (enrollmentData.content || []);

    const enrolledCourseIds = new Set(
      enrollmentList.map(item => Number(item.courseId))
    );

    const courseList = $("#student-course-list");

    if (!courseList) return;

    if (!courseData || courseData.length === 0) {
      courseList.innerHTML = `
        <p class="empty">No courses available.</p>
      `;
      return;
    }

    courseList.innerHTML = courseData.map(course => {
      const alreadyEnrolled = enrolledCourseIds.has(Number(course.id));

      return `
        <div class="card student-available-course-card">

          <h3>${escapeHtml(course.title)}</h3>

          <p>
            Fee:
            ${escapeHtml(course.fee)}
          </p>

          ${alreadyEnrolled ? `
            <button type="button" disabled>
              Already Enrolled
            </button>
          ` : `
            <button
              type="button"
              class="enroll-course-button"
              data-course-id="${escapeHtml(course.id)}">
              Enroll
            </button>
          `}

        </div>
      `;
    }).join("");

  } catch (error) {
    console.error("Student courses error:", error);
    showToast(error.message);
  }
}

// ---------------- ENROLL STUDENT IN COURSE ----------------

document.addEventListener("click", async event => {
  const button = event.target.closest(".enroll-course-button");

  if (!button) return;

  if (!currentStudent) {
    showToast("Please login as a student");
    return;
  }

  const courseId = button.dataset.courseId;

  button.disabled = true;

  try {
    await api("/api/enrollments", {
      method: "POST",
      body: JSON.stringify({
        studentId: currentStudent.id,
        courseId: Number(courseId)
      })
    });

    showToast("Enrolled in course successfully");

    await loadStudentCourses();
    await loadStudentDashboard();

  } catch (error) {
    console.error("Course enrollment error:", error);
    showToast(error.message);

  } finally {
    button.disabled = false;
  }
});

// ---------------- STUDENT PROFILE ----------------

function loadStudentProfile() {
  if (!currentStudent) return;

  const emailField = $("#profile-email");
  const nameField = $("#profile-name");
  const addressField = $("#profile-address");
  const phoneField = $("#profile-phone");

  if (emailField) {
    emailField.value = currentStudent.email || "";
  }

  if (nameField) {
    nameField.value = currentStudent.name || "";
  }

  if (addressField) {
    addressField.value = currentStudent.profileAddress || "";
  }

  if (phoneField) {
    phoneField.value = currentStudent.profilePhone || "";
  }
}

// Save Student Profile

$("#profile-form")?.addEventListener("submit", async event => {
  event.preventDefault();

  if (!currentStudent) {
    showToast("Please login as a student");
    return;
  }

  const address = $("#profile-address")?.value.trim() || "";
  const phoneNumber = $("#profile-phone")?.value.trim() || "";

  try {
    await api(`/api/students/${currentStudent.id}/profile`, {
      method: "PUT",
      body: JSON.stringify({
        address,
        phoneNumber
      })
    });

    currentStudent.profileAddress = address;
    currentStudent.profilePhone = phoneNumber;

    showToast("Profile updated successfully");

  } catch (error) {
    console.error("Profile update error:", error);
    showToast(error.message);
  }
});

// ---------------- DIALOG CLOSE ----------------

document.querySelectorAll("[data-close]").forEach(button => {
  button.addEventListener("click", () => {
    const dialog = $(`#${button.dataset.close}`);

    if (dialog) dialog.close();
  });
});

// ---------------- NAVIGATION BUTTONS ----------------

document.querySelectorAll("[data-view]").forEach(button => {
  button.addEventListener("click", async () => {
    const view = button.dataset.view;

    showView(view);

    if (view === "dashboard") {
      await loadDashboard();
    }

    if (view === "students") {
      await loadStudents();
    }

    if (view === "courses") {
      await loadCourses();
    }

    if (view === "clubs") {
      await loadClubs();
    }

    if (view === "student-dashboard") {
      await loadStudentDashboard();
    }

    if (view === "student-courses") {
      await loadStudentCourses();
    }

    if (view === "student-profile") {
      loadStudentProfile();
    }
  });
});

// ---------------- LOGIN ----------------

const loginForm = $("#login-form");

if (loginForm) {
  loginForm.addEventListener("submit", async event => {
    event.preventDefault();

    const role = $("#role").value;
    const email = $("#email").value.trim().toLowerCase();
    const password = $("#password").value;

    // ADMIN LOGIN

    if (
      role === "admin" &&
      email === "admin@school.com" &&
      password === "admin"
    ) {
      currentRole = "admin";

      $("#login-screen").classList.add("hidden");
      $("#app").classList.remove("hidden");

      $("#admin-nav").classList.remove("hidden");
      $("#student-nav").classList.add("hidden");

      if ($("#role-label")) {
        $("#role-label").textContent = "Administration";
      }

      showView("dashboard");

      await loadDashboard();

      showToast("Admin login successful");
      return;
    }

    // STUDENT LOGIN

    if (role === "student") {
      if (!email || !password) {
        showToast("Enter student email and password");
        return;
      }

      try {
        const data = await api("/api/students?page=0&size=100");

        const studentList = data.content || data;

        const student = studentList.find(
          item => item.email?.trim().toLowerCase() === email
        );

        if (!student) {
          showToast("Student email not found");
          return;
        }

        currentStudent = student;
        currentRole = "student";

        $("#login-screen").classList.add("hidden");
        $("#app").classList.remove("hidden");

        $("#admin-nav").classList.add("hidden");
        $("#student-nav").classList.remove("hidden");

        if ($("#role-label")) {
          $("#role-label").textContent = student.name;
        }

        showView("student-dashboard");

        await loadStudentDashboard();

        showToast("Student login successful");

      } catch (error) {
        console.error("Student login error:", error);
        showToast(error.message);
      }

      return;
    }

    showToast("Invalid login details");
  });
}

// ---------------- LOGOUT ----------------

$("#logout-button")?.addEventListener("click", () => {
  location.reload();
});

// ---------------- INITIAL LOAD ----------------

document.addEventListener("DOMContentLoaded", () => {
  // Dashboard loads after successful login.
});