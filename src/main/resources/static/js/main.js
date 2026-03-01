// Hamburger Menu Functionality
const menuBtn = document.getElementById("menu-btn");
const navLinks = document.getElementById("nav-links");
const navContainer = document.querySelector(".nav-container");
const menuBtnIcon = menuBtn.querySelector("i");
const body = document.body; // ✅ Add this

menuBtn.addEventListener("click", () => {
  navContainer.classList.toggle("active");
  navLinks.classList.toggle("open");

  const isOpen = navContainer.classList.contains("active");
  menuBtnIcon.setAttribute(
    "class",
    isOpen ? "ri-close-line" : "ri-menu-3-line"
  );

  // ✅ Prevent background scroll when menu is open
  document.body.classList.toggle("nav-open", isOpen); 
});

// Close menu when clicking on nav links
navLinks.addEventListener("click", (e) => {
  if (e.target.tagName === "A") {
    navContainer.classList.remove("active");
    navLinks.classList.remove("open");
    menuBtnIcon.setAttribute("class", "ri-menu-3-line");

    // ✅ Restore scroll when menu closes
     document.body.classList.remove("nav-open"); 
  }
});

// ScrollReveal animations
const scrollRevealOption = {
  distance: "50px",
  origin: "bottom",
  duration: 1000,
};

ScrollReveal().reveal(".header__content h1", {
  ...scrollRevealOption
});
ScrollReveal().reveal(".header__content .section__description", {
  ...scrollRevealOption,
  delay: 500
});
ScrollReveal().reveal(".header__content form", {
  ...scrollRevealOption,
  delay: 1000
});
ScrollReveal().reveal(".header__content img", {
  ...scrollRevealOption,
  origin: "left",
  delay: 1500
});

// Initialize Swiper (if used)
const swiper = new Swiper(".swiper", {
  loop: true,
});
