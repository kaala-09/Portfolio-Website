document.addEventListener('DOMContentLoaded', function () {
    AOS.init({ duration: 800, once: true });
    const loader = document.getElementById('loader');
    if (loader) {
        setTimeout(() => loader.style.display = 'none', 900);
    }

    const backToTop = document.getElementById('backToTop');
    if (backToTop) {
        window.addEventListener('scroll', () => {
            backToTop.style.display = window.scrollY > 500 ? 'block' : 'none';
        });
        backToTop.addEventListener('click', () => window.scrollTo({ top: 0, behavior: 'smooth' }));
    }
});
