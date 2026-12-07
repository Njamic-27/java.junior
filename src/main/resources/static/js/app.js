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

    // Forms with the needs-validation class check their fields in the browser before sending:
    // a field turns red when it is left empty or invalid and turns back as soon as it is fixed.
    // The server validates again and has the final word.
    const showValidity = field => {
        const valid = field.checkValidity();
        field.classList.toggle('is-invalid', !valid);
        let feedback = field.parentElement.querySelector('.invalid-feedback.client-feedback');
        if (valid) {
            feedback?.remove();
            return;
        }
        if (!feedback) {
            feedback = document.createElement('div');
            feedback.className = 'invalid-feedback client-feedback';
            field.parentElement.querySelectorAll('.invalid-feedback').forEach(old => old.remove());
            field.insertAdjacentElement('afterend', feedback);
        }
        feedback.textContent = field.validationMessage;
    };

    document.querySelectorAll('form.needs-validation').forEach(form => {
        const fields = () => form.querySelectorAll('input:not([type=hidden]), select, textarea');

        form.addEventListener('focusout', event => {
            if (event.target.matches('input, select, textarea')) {
                showValidity(event.target);
            }
        });
        form.addEventListener('input', event => {
            if (event.target.classList.contains('is-invalid')) {
                showValidity(event.target);
            }
        });
        form.addEventListener('submit', event => {
            const invalid = [...fields()].filter(field => !field.checkValidity());
            fields().forEach(field => {
                if (!field.checkValidity()) {
                    showValidity(field);
                }
            });
            if (invalid.length > 0) {
                event.preventDefault();
                invalid[0].focus();
            }
        });
    });

    // New order form: add and remove item rows and show line totals and the total while typing.
    const itemsTable = document.querySelector('[data-items]');
    if (itemsTable) {
        const body = itemsTable.tBodies[0];
        const template = document.getElementById('item-row-template');
        const currency = document.getElementById('currency');
        const totalOutput = itemsTable.querySelector('[data-live-total]');
        const number = new Intl.NumberFormat('en-US', {minimumFractionDigits: 2, maximumFractionDigits: 2});
        const money = cents => `${number.format(cents / 100)} ${currency.value.trim().toUpperCase()}`.trim();

        const recalculate = () => {
            let totalCents = 0;
            [...body.rows].forEach(row => {
                const quantity = Number.parseInt(row.querySelector('[data-item=quantity]').value, 10);
                const price = Number.parseFloat(row.querySelector('[data-item=price]').value);
                const valid = quantity > 0 && price >= 0;
                const lineCents = valid ? Math.round(price * 100) * quantity : 0;
                row.querySelector('[data-line-total]').textContent = valid ? money(lineCents) : '–';
                totalCents += lineCents;
            });
            totalOutput.textContent = money(totalCents);
        };

        // Keeps the request parameters items[0], items[1], ... without gaps after a row is removed.
        const renumber = () => [...body.rows].forEach((row, index) => {
            row.querySelectorAll('[name^="items["]').forEach(field => {
                field.name = field.name.replace(/^items\[\d+]/, `items[${index}]`);
                field.id = field.id.replace(/^items\d+/, `items${index}`);
            });
        });

        itemsTable.querySelector('[data-add-item]').addEventListener('click', () => {
            body.insertAdjacentHTML('beforeend', template.innerHTML.replaceAll('__INDEX__', body.rows.length));
            body.rows[body.rows.length - 1].querySelector('[data-item=name]').focus();
            recalculate();
        });

        body.addEventListener('click', event => {
            const remove = event.target.closest('[data-remove-item]');
            if (!remove) {
                return;
            }
            const row = remove.closest('tr');
            if (body.rows.length > 1) {
                row.remove();
                renumber();
            } else {
                row.querySelectorAll('input').forEach(input => {
                    input.value = '';
                    input.classList.remove('is-invalid');
                });
                row.querySelectorAll('.invalid-feedback').forEach(feedback => feedback.remove());
            }
            recalculate();
        });

        body.addEventListener('input', recalculate);
        currency.addEventListener('input', recalculate);
        recalculate();
    }
})();
