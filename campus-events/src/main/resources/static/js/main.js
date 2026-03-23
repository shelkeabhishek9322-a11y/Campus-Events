/**
 * Campus Events — Main JavaScript
 * Handles: sidebar toggle, auto-dismiss alerts, nav scroll effects
 */

document.addEventListener('DOMContentLoaded', function () {

    // ---- 1. Mobile Sidebar Toggle (Admin pages) ----
    const sidebarToggle = document.getElementById('sidebarToggle');
    const adminSidebar  = document.querySelector('.admin-sidebar');
    const adminMain     = document.querySelector('.admin-main');

    if (sidebarToggle && adminSidebar) {
        sidebarToggle.addEventListener('click', function () {
            adminSidebar.classList.toggle('open');
        });

        // Close sidebar when clicking outside on mobile
        document.addEventListener('click', function (e) {
            if (window.innerWidth < 992 &&
                adminSidebar.classList.contains('open') &&
                !adminSidebar.contains(e.target) &&
                !sidebarToggle.contains(e.target)) {
                adminSidebar.classList.remove('open');
            }
        });
    }

    // ---- 2. Auto-dismiss success alerts after 5 seconds ----
    document.querySelectorAll('.alert-success, .alert-info').forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
            if (bsAlert) bsAlert.close();
        }, 5000);
    });

    // ---- 3. Navbar scroll effect (adds shadow on scroll) ----
    const mainNav = document.getElementById('mainNav');
    if (mainNav) {
        window.addEventListener('scroll', function () {
            if (window.scrollY > 20) {
                mainNav.style.boxShadow = '0 4px 20px rgba(0,0,0,0.4)';
            } else {
                mainNav.style.boxShadow = 'none';
            }
        });
    }

    // ---- 4. Highlight active nav link based on current URL path ----
    const currentPath = window.location.pathname;
    document.querySelectorAll('.nav-link').forEach(function (link) {
        const href = link.getAttribute('href');
        if (href && href !== '/' && currentPath.startsWith(href)) {
            link.classList.add('active');
        } else if (href === '/' && currentPath === '/') {
            link.classList.add('active');
        }
    });

    // ---- 5. Confirm delete with a better UX message ----
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
        el.addEventListener('click', function (e) {
            const msg = el.getAttribute('data-confirm') || 'Are you sure?';
            if (!confirm(msg)) e.preventDefault();
        });
    });

    // ---- 6. Form validation feedback (Bootstrap 5 style) ----
    const forms = document.querySelectorAll('form[novalidate]');
    forms.forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });

    // ---- 7. Animate stat numbers on scroll (home page) ----
    const statNumbers = document.querySelectorAll('.stat-number');
    if (statNumbers.length > 0 && 'IntersectionObserver' in window) {
        const observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    const el  = entry.target;
                    const raw = el.textContent.replace(/[^0-9]/g, '');
                    const end = parseInt(raw, 10);
                    if (!isNaN(end) && end > 0) {
                        animateCounter(el, end);
                    }
                    observer.unobserve(el);
                }
            });
        }, { threshold: 0.5 });

        statNumbers.forEach(function (el) { observer.observe(el); });
    }

    function animateCounter(el, end) {
        const suffix = el.textContent.replace(/[0-9]/g, ''); // preserve '+', 'K%', etc.
        const duration = 800;
        const start = 0;
        const startTime = performance.now();

        function step(timestamp) {
            const elapsed  = timestamp - startTime;
            const progress = Math.min(elapsed / duration, 1);
            const eased    = 1 - Math.pow(1 - progress, 3); // ease-out cubic
            el.textContent = Math.round(start + (end - start) * eased) + suffix;
            if (progress < 1) requestAnimationFrame(step);
        }
        requestAnimationFrame(step);
    }

    // ---- 8. Smooth scroll for anchor links ----
    document.querySelectorAll('a[href^="#"]').forEach(function (anchor) {
        anchor.addEventListener('click', function (e) {
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                e.preventDefault();
                target.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }
        });
    });

});
