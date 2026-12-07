/* Restaurant orders - small enhancements on top of the server-rendered pages. */
(() => {
    'use strict';

    // Forms with data-confirm ask before submitting, e.g. before deleting a buyer.
    document.querySelectorAll('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', event => {
            if (!window.confirm(form.dataset.confirm)) {
                event.preventDefault();
            }
        });
    });

    // Table rows with data-href open their page when clicked anywhere outside a link or button.
    document.querySelectorAll('tr[data-href]').forEach(row => {
        row.addEventListener('click', event => {
            if (!event.target.closest('a, button, input, select, label')) {
                window.location.href = row.dataset.href;
            }
        });
    });
})();
