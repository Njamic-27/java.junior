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
    // Listening on the document also covers rows that are replaced later (see the order list below).
    document.addEventListener('click', event => {
        const row = event.target.closest('tr[data-href]');
        if (row && !event.target.closest('a, button, input, select, label')) {
            window.location.href = row.dataset.href;
        }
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

    // Order list: sorting and filtering replace the list in place instead of loading a new page, so the
    // page keeps its scroll position. The address bar is updated, so links, reloading and Back still work.
    // Without JavaScript the same links and form simply load the page.
    const liveList = document.querySelector('[data-live-list]');
    if (liveList) {
        const isThisList = url => url.origin === location.origin && url.pathname === location.pathname;

        const show = async (url, addToHistory) => {
            const focusedId = document.activeElement?.id;
            liveList.setAttribute('aria-busy', 'true');
            try {
                const response = await fetch(url, {headers: {Accept: 'text/html'}});
                const page = new DOMParser().parseFromString(await response.text(), 'text/html');
                const fresh = page.querySelector('[data-live-list]');
                if (!response.ok || !fresh || !isThisList(new URL(response.url))) {
                    throw new Error(`Unexpected answer for ${url}`);
                }
                liveList.replaceChildren(...fresh.childNodes);
                document.title = page.title;
                if (addToHistory) {
                    history.pushState(null, '', url);
                }
                if (focusedId) {
                    document.getElementById(focusedId)?.focus({preventScroll: true});
                }
            } catch {
                // E.g. the session has expired: load the page the normal way, which leads to the login page.
                location.href = url;
            } finally {
                liveList.removeAttribute('aria-busy');
            }
        };

        liveList.addEventListener('click', event => {
            const link = event.target.closest('a[href]');
            const newTab = event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey;
            if (link && !newTab && isThisList(new URL(link.href))) {
                event.preventDefault();
                show(new URL(link.href), true);
            }
        });

        liveList.addEventListener('submit', event => {
            const form = event.target;
            if (event.defaultPrevented || form.method !== 'get') {
                return;
            }
            event.preventDefault();
            const url = new URL(form.action);
            new FormData(form).forEach((value, name) => {
                if (value !== '') {
                    url.searchParams.append(name, value);
                }
            });
            show(url, true);
        });

        // Status and payment choices apply as soon as they are switched on or off.
        liveList.addEventListener('change', event => {
            if (event.target.matches('.btn-check')) {
                event.target.form.requestSubmit();
            }
        });

        window.addEventListener('popstate', () => show(new URL(location.href), false));
    }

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
