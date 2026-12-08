(function () {
    function ready() {
        document.body.classList.add("aqua-loaded");
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", ready);
    } else {
        ready();
    }
})();
