/*
 * Shared JavaScript for the logged-in pages.
 *
 * Collapsible sidebar (desktop only):
 *   The button with id "sidebarToggle" in the top bar adds or removes the class
 *   "sidebar-collapsed" on the <html> element. style.css then shows the sidebar
 *   as a narrow strip of icons. The choice is saved in localStorage so it stays
 *   the same when you open another page. (The <head> in fragments/layout.html
 *   applies the saved choice early, so the page does not flicker.)
 */
(function () {
    var STORAGE_KEY = 'sidebarCollapsed';
    var button = document.getElementById('sidebarToggle');
    if (!button) {
        return;   // pages without a sidebar (landing, login)
    }

    function setCollapsed(collapsed) {
        document.documentElement.classList.toggle('sidebar-collapsed', collapsed);
        var label = collapsed ? 'Expand menu' : 'Collapse menu';
        button.setAttribute('aria-expanded', String(!collapsed));
        button.setAttribute('aria-label', label);
        button.setAttribute('title', label);
    }

    setCollapsed(localStorage.getItem(STORAGE_KEY) === '1');

    button.addEventListener('click', function () {
        var collapsed = !document.documentElement.classList.contains('sidebar-collapsed');
        localStorage.setItem(STORAGE_KEY, collapsed ? '1' : '0');
        setCollapsed(collapsed);
    });
})();
