const modal = document.getElementById("modal");

document.getElementById("open-modal-button").addEventListener("click", () => {
    modal.classList.add("open");
});
document.getElementById("close-button").addEventListener("click", () => {
    modal.classList.remove("open");
});
document.getElementById("cancel-button").addEventListener("click", () => {
    modal.classList.remove("open");
});
modal.addEventListener("click", (e) => {
    if (e.target === modal) modal.classList.remove("open");
});
