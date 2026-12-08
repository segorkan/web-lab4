function checkIfInsideFigure(r, x, y) {
    if (x >= 0 && y <= 0) return x <= r && y >= -r;
    if (x <= 0 && y <= 0) return x * x + y * y <= r * r / 4;
    if (x <= 0 && y >= 0) return y <= x / 2 + y / 2;
    return false;
}

const canvas = document.getElementById("graph");
const context = canvas.getContext("2d");

context.lineWidth = 1;
context.fillStyle = "#378CFA";

drawFigure(context, [3]);

context.strokeStyle = "black";
drawCoords(canvas, context);

const form = document.getElementById("check-form");
const x_error = document.querySelector("#x-error");
const y_error = document.querySelector("#y-error");
const r_error = document.querySelector("#r-error");
const clear_button = document.querySelector(".clear-group button");
const r_element = document.querySelector("#r-checkbox");
const y_element = document.querySelector("#y-input");
const x_element = document.querySelector("#x-radio");
const bad_error_label = document.querySelector("#bad_error");

const INT = /^-?\d{1,9}$/;
const DECIMAL = /-?\d+([.,]\d+)?$/;
const VALID_MESSAGE = "Верное значение.";

class ValidationException extends Error {}

function validateX(s) {
    if (s == null || s.trim() === "") {
        throw new ValidationException("Не введён X.");
    }
    return Number(s);
}

function validateY(s) {
    if (s == null || s.trim() === "") {
        throw new ValidationException("Не введён Y.");
    }
    if (!DECIMAL.test(s.trim())) {
        throw new ValidationException("Y должен быть числом");
    }
    const y = parseFloat(s.trim().replace(',', '.'));
    if (y <= -5 || y >= 5) {
        throw new ValidationException("Y должен быть в интервале (-5, 5)");
    }
    return y;
}

function validateR(values) {
    if (values.length === 0) {
        throw new ValidationException("Выберите хотя бы одно значение R.");
    }
    return values.map(v => Number(v));  
}

form.addEventListener("submit", (event) => {
    event.preventDefault();
    let is_wrong = false;
    let y;
    let x;
    bad_error_label.textContent = "";
    let rs = Array.from(r_element.querySelectorAll('input[name="r"]:checked')).map(box => box.value);

    try {
        validateR(rs);
        r_error.textContent = "";
        r_element.classList.remove("error");
    } catch (e) {
        r_error.textContent = e.message;
        r_element.classList.add("error");
        is_wrong = true;
    }

    try {
        y = validateY(y_element.value);
        y_error.textContent = "";
        y_element.classList.remove("error");
    } catch (e) {
        y_error.textContent = e.message;
        y_element.classList.add("error");
        is_wrong = true;
    }

    const selectedX = document.querySelector('input[name="x"]:checked');
    try {
        if (!selectedX) {
            throw new ValidationException("Не выбран X.");
        }
        x = validateX(selectedX.value);
        x_error.textContent = "";
        x_element.classList.remove("error");
    } catch (e) {
        x_error.textContent = e.message;
        x_element.classList.add("error");
        is_wrong = true;
    }

    form.submit();
});

canvas.addEventListener("click", (event) => {
    bad_error_label.textContent = "";
    let rs = Array.from(r_element.querySelectorAll('input[name="r"]:checked')).map(box => box.value);
    y_element.classList.remove("error");
    y_error.textContent = "";
    bad_error_label.textContent = "";
    r_element.classList.remove("error");
    r_error.textContent = "";
    bad_error_label.textContent = "";
    
    try {
        validateR(rs);
        r_error.textContent = "";
        r_element.classList.remove("error");
    } catch (e) {
        r_error.textContent = e.message;
        r_element.classList.add("error");
        return;
    }

    const rect = canvas.getBoundingClientRect();
    const px = (event.clientX - rect.left) * (canvas.width / rect.width);
    const py = (event.clientY - rect.top) * (canvas.height / rect.height);
    const x = Number(((px - canvas.width / 2) / 40).toFixed(3));
    const y = Number(((canvas.height / 2 - py) / 40).toFixed(3));

    const tempForm = document.createElement("form");
    tempForm.method = "POST";
    tempForm.action = "checkAreaClick";
    const input = document.createElement("input");
    input.type = "hidden";
    input.name = "clickEvent";
    input.value = "true";
    tempForm.appendChild(input);

    for (const value of rs) {
        const input = document.createElement("input");
        input.type = "hidden";
        input.name = "r";
        input.value = value;
        tempForm.appendChild(input);
    }

    let tempInput = document.createElement("input");
    tempInput.type = "hidden";
    tempInput.name = "x";
    tempInput.value = x;
    tempForm.appendChild(tempInput);
    tempInput = document.createElement("input");
    tempInput.type = "hidden";
    tempInput.name = "y";
    tempInput.value = y;
    tempForm.appendChild(tempInput);

    
    document.body.appendChild(tempForm);
    tempForm.submit();
    document.body.removeChild(tempForm);
});


clear_button.addEventListener("click", () => {
    form.reset();
    r_element.classList.remove("error");
    y_element.classList.remove("error");
    x_element.classList.remove("error");
    x_error.textContent = "";
    y_error.textContent = "";
    r_error.textContent = "";
    bad_error_label.textContent = "";
});

y_element.addEventListener("input", () => {
    y_element.classList.remove("error");
    y_error.textContent = "";
    bad_error_label.textContent = "";
});

r_element.addEventListener("input", () => {
    r_element.classList.remove("error");
    r_error.textContent = "";
    bad_error_label.textContent = "";

    let rs = Array.from(r_element.querySelectorAll('input[name="r"]:checked')).map(box => box.value);
    try {
        validateR(rs);
    } catch (e) {
        return; 
    }

    context.clearRect(0, 0, canvas.width, canvas.height);
    context.lineWidth = 1;
    drawFigure(context, rs);
    context.strokeStyle = "black";
    drawCoords(canvas, context);
});

let previouslySelected = null;

x_element.addEventListener("change", () => {
    x_element.classList.remove("error");
    x_error.textContent = "";
    bad_error_label.textContent = "";
});

x_element.addEventListener("click", (event) => {
    const clicked = event.target;
    if (clicked === previouslySelected) {
        clicked.checked = false;
        previouslySelected = null;
    } else {
        previouslySelected = clicked;
    }
    x_element.classList.remove("error");
    x_error.textContent = "";
    bad_error_label.textContent = "";
});