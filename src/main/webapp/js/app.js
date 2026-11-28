/* Client-side form validation, delete confirmation and table search. */
(function () {
    'use strict';

    function messageFor(el) {
        if (el.dataset.msg && !el.validity.valueMissing) return el.dataset.msg;
        const v = el.validity;
        if (v.valueMissing) return 'This field is required.';
        if (v.typeMismatch) return 'Enter a valid ' + (el.type === 'email' ? 'email address.' : 'value.');
        if (v.tooShort) return 'Must be at least ' + el.minLength + ' characters.';
        if (v.tooLong) return 'Must be at most ' + el.maxLength + ' characters.';
        if (v.patternMismatch) return el.dataset.msg || 'Invalid format.';
        return el.validationMessage || 'Invalid value.';
    }

    function setError(el, msg) {
        let box = el.parentElement.querySelector('.field-error[data-for="' + el.id + '"]');
        if (msg) {
            el.classList.add('invalid');
            if (!box) {
                box = document.createElement('small');
                box.className = 'field-error';
                box.dataset.for = el.id;
                el.insertAdjacentElement('afterend', box);
            }
            box.textContent = msg;
        } else {
            el.classList.remove('invalid');
            if (box) box.remove();
        }
    }

    function check(el) {
        el.setCustomValidity('');
        if (el.dataset.match) {
            const other = document.querySelector(el.dataset.match);
            if (other && el.value !== other.value) el.setCustomValidity('Passwords do not match.');
        }
        const ok = el.checkValidity();
        setError(el, ok ? '' : (el.validity.customError ? el.validationMessage : messageFor(el)));
        return ok;
    }

    document.querySelectorAll('form.needs-validation').forEach(function (form) {
        function fields() {
            return form.querySelectorAll('input:not([type=hidden]), select, textarea');
        }

        form.addEventListener('focusout', function (event) {
            if (event.target.matches('input:not([type=hidden]), select, textarea')) check(event.target);
        });
        form.addEventListener('input', function (event) {
            if (event.target.matches('input:not([type=hidden]), select, textarea')
                && event.target.classList.contains('invalid')) check(event.target);
        });

        form.addEventListener('submit', function (e) {
            let firstBad = null;
            fields().forEach(function (el) {
                if (!check(el) && !firstBad) firstBad = el;
            });
            if (firstBad) {
                e.preventDefault();
                firstBad.focus();
            }
        });
    });

    const courseRows = document.getElementById('courseRows');
    const addCourse = document.getElementById('addCourse');
    if (courseRows && addCourse) {
        let nextCourseId = courseRows.querySelectorAll('.course-score-row').length;
        addCourse.addEventListener('click', function () {
            while (document.getElementById('courseName' + nextCourseId)) nextCourseId++;
            const row = document.createElement('div');
            row.className = 'row course-score-row';
            row.innerHTML = '<div><label for="courseName' + nextCourseId + '">Course</label>'
                + '<input type="text" id="courseName' + nextCourseId + '" name="courseName" required minlength="2" maxlength="100"></div>'
                + '<div><label for="courseScore' + nextCourseId + '">Score (%)</label>'
                + '<input type="number" id="courseScore' + nextCourseId + '" name="courseScore" min="0" max="100" step="0.01">'
                + '<button type="button" class="btn btn-small btn-secondary remove-course">Remove</button></div>';
            courseRows.appendChild(row);
            nextCourseId++;
        });
        courseRows.addEventListener('click', function (event) {
            if (!event.target.classList.contains('remove-course')) return;
            const rows = courseRows.querySelectorAll('.course-score-row');
            const row = event.target.closest('.course-score-row');
            if (rows.length === 1) {
                row.querySelectorAll('input').forEach(function (input) { input.value = ''; });
            } else {
                row.remove();
            }
        });
    }

    // Confirm before destructive actions
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            if (!window.confirm(form.dataset.confirm)) e.preventDefault();
        });
    });

    // Live search for admin tables
    document.querySelectorAll('.table-filter').forEach(function (input) {
        const table = document.querySelector(input.dataset.target);
        if (!table) return;
        input.addEventListener('input', function () {
            const q = input.value.trim().toLowerCase();
            table.querySelectorAll('tbody tr').forEach(function (row) {
                row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
            });
        });
    });

    // Feedback character counter
    const fb = document.getElementById('feedbackText');
    const counter = document.getElementById('charCount');
    if (fb && counter) {
        const update = function () { counter.textContent = fb.value.length; };
        fb.addEventListener('input', update);
        update();
    }
})();
