/*
    Name: Zijian Zheng
    Student ID: 1580881
    BIT235 Assessment 2 Part B

    Client side validation, used together with the HTML attributes (required,
    minlength, maxlength) and the server side Bean Validation in the model classes.
    This is the second validation technique required by the brief.
*/
(function () {
    "use strict";

    /** Shows a red message under a field and marks the field invalid. */
    function showError(field, message) {
        clearError(field);
        var span = document.createElement("span");
        span.className = "field-error js-error";
        span.textContent = message;
        field.insertAdjacentElement("afterend", span);
        field.setAttribute("aria-invalid", "true");
    }

    function clearError(field) {
        field.removeAttribute("aria-invalid");
        var next = field.nextElementSibling;
        if (next && next.classList.contains("js-error")) {
            next.remove();
        }
    }

    /** Stops the submit when any rule in the checker fails. */
    function validate(form, checker) {
        var ok = true;
        var fields = form.querySelectorAll("input, textarea, select");
        for (var i = 0; i < fields.length; i++) {
            clearError(fields[i]);
        }
        var problems = checker(form);
        problems.forEach(function (problem) {
            showError(problem.field, problem.message);
            ok = false;
        });
        if (!ok) {
            var first = form.querySelector("[aria-invalid='true']");
            if (first) {
                first.focus();
            }
        }
        return ok;
    }

    document.addEventListener("DOMContentLoaded", function () {

        /* ------------------------- login form ------------------------- */
        var loginForm = document.getElementById("loginForm");
        if (loginForm) {
            loginForm.addEventListener("submit", function (event) {
                var ok = validate(loginForm, function (form) {
                    var problems = [];
                    var user = form.querySelector("#username");
                    var pass = form.querySelector("#password");
                    if (!user.value.trim()) {
                        problems.push({ field: user, message: "Please enter your username." });
                    }
                    if (!pass.value) {
                        problems.push({ field: pass, message: "Please enter your password." });
                    }
                    return problems;
                });
                if (!ok) {
                    event.preventDefault();
                }
            });
        }

        /* ------------------------ register form ----------------------- */
        var registerForm = document.getElementById("registerForm");
        if (registerForm) {
            registerForm.addEventListener("submit", function (event) {
                var ok = validate(registerForm, function (form) {
                    var problems = [];
                    var user = form.querySelector("#username");
                    var pass = form.querySelector("#password");
                    var confirm = form.querySelector("#confirmPassword");
                    if (user.value.trim().length < 3) {
                        problems.push({ field: user, message: "Username must be at least 3 characters." });
                    }
                    if (pass.value.length < 3) {
                        problems.push({ field: pass, message: "Password must be at least 3 characters." });
                    }
                    if (pass.value !== confirm.value) {
                        problems.push({ field: confirm, message: "The two passwords do not match." });
                    }
                    return problems;
                });
                if (!ok) {
                    event.preventDefault();
                }
            });
        }

        /* --------------------- article create / edit ------------------- */
        var articleForm = document.getElementById("articleForm");
        if (articleForm) {
            articleForm.addEventListener("submit", function (event) {
                var ok = validate(articleForm, function (form) {
                    var problems = [];
                    var title = form.querySelector("#title");
                    var content = form.querySelector("#content");
                    var category = form.querySelector("#categoryId");

                    if (title.value.trim().length < 3) {
                        problems.push({ field: title, message: "Title must be at least 3 characters." });
                    }
                    if (content.value.trim().length < 20) {
                        problems.push({ field: content, message: "Content must be at least 20 characters." });
                    }
                    if (!category.value) {
                        problems.push({ field: category, message: "Please choose a category." });
                    }
                    return problems;
                });
                if (!ok) {
                    event.preventDefault();
                }
            });
        }

        /* -------------------------- category form ---------------------- */
        var categoryForm = document.getElementById("categoryForm");
        if (categoryForm) {
            categoryForm.addEventListener("submit", function (event) {
                var ok = validate(categoryForm, function (form) {
                    var problems = [];
                    var name = form.querySelector("#name");
                    if (name.value.trim().length < 2) {
                        problems.push({ field: name, message: "Category name must be at least 2 characters." });
                    }
                    return problems;
                });
                if (!ok) {
                    event.preventDefault();
                }
            });
        }

        /* ------------------- delete confirmation modal ----------------- */
        /* Clicking Delete on the admin list opens a small dialog. The hidden form
           is only submitted when the admin presses Delete inside the dialog. */
        var backdrop = document.getElementById("deleteModal");
        if (backdrop) {
            var deleteForm = document.getElementById("deleteForm");
            var deleteText = document.getElementById("deleteQuestion");

            document.querySelectorAll("[data-delete-action]").forEach(function (button) {
                button.addEventListener("click", function () {
                    var action = button.getAttribute("data-delete-action");
                    var label = button.getAttribute("data-delete-label") || "this item";
                    deleteForm.setAttribute("action", action);
                    deleteText.textContent = "Are you sure you want to delete \"" + label + "\"? "
                        + "This action cannot be undone.";
                    backdrop.classList.add("open");
                });
            });

            document.querySelectorAll("[data-close-modal]").forEach(function (button) {
                button.addEventListener("click", function () {
                    backdrop.classList.remove("open");
                });
            });

            backdrop.addEventListener("click", function (event) {
                if (event.target === backdrop) {
                    backdrop.classList.remove("open");
                }
            });

            document.addEventListener("keydown", function (event) {
                if (event.key === "Escape") {
                    backdrop.classList.remove("open");
                }
            });
        }
    });
})();
