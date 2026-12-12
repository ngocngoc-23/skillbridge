(function () {
  "use strict";
  document.addEventListener("click", function (event) {
    var button = event.target.closest("[data-toggle-password]");
    if (!button) return;
    var inputId = button.getAttribute("data-toggle-password");
    var input = document.getElementById(inputId);
    if (!input) return;

    var showing = input.type === "password";
    input.type = showing ? "text" : "password";
    button.setAttribute("aria-label", showing ? "Ẩn mật khẩu" : "Hiện mật khẩu");
    button.setAttribute("aria-pressed", showing ? "true" : "false");
    var use = button.querySelector("use");
    if (use) {
      var icon = showing ? "#i-eye-off" : "#i-eye";
      use.setAttribute("href", icon);
      use.setAttributeNS("http://www.w3.org/1999/xlink", "xlink:href", icon);
    }
  });
})();
