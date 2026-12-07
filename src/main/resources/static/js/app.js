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
})();
