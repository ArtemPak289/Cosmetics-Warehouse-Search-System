const $ = (selector) => document.querySelector(selector);
const currency = new Intl.NumberFormat("en-US", {
  style: "currency",
  currency: "USD",
});
const cards = [...document.querySelectorAll(".card")];
const items = cards.map((card) => {
  const { category, stock, price, info, origin } = card.dataset;
  const name = card.querySelector("strong").textContent;
  const brand = card.querySelector("small").textContent;
  const sku = card.querySelector(".sku").textContent;
  return {
    card,
    name,
    brand,
    category,
    stock: +stock,
    price: +price,
    origin,
    info,
    search: [category, name, brand, sku, info, origin].join(" ").toLowerCase(),
  };
});
$("#total").textContent = items.length;
$("#units").textContent = items.reduce((sum, i) => sum + i.stock, 0);
$("#value").textContent = currency.format(
  items.reduce((sum, i) => sum + i.price * i.stock, 0),
);

const dialog = $("dialog");
for (const item of items) {
  item.card.onclick = () => {
    $("#picture").className = item.card.classList[1];
    $("#picture").replaceChildren(
      item.card.querySelector(".scene").cloneNode(true),
    );
    $("#details small").textContent = item.brand + " · " + item.category;
    $("#title").textContent = item.name;
    $("#details p").textContent = item.info;
    $("dl").replaceChildren();
    for (const [key, value] of Object.entries({
      Origin: item.origin,
      "Unit price": currency.format(item.price),
      "Units on hand": item.stock,
      "Stock value": currency.format(item.stock * item.price),
    })) {
      const label = document.createElement("dt"),
        data = document.createElement("dd");
      label.textContent = key;
      data.textContent = value;
      $("dl").append(label, data);
    }
    dialog.showModal();
  };
}

const form = $("main form");
let active = "All products";
const sorters = {
  name: (a, b) => a.name.localeCompare(b.name),
  price: (a, b) => a.price - b.price,
  high: (a, b) => b.price - a.price,
  stock: (a, b) => a.stock - b.stock,
};
const levels = {
  all: () => true,
  in: (n) => n > 0,
  low: (n) => n > 0 && n < 20,
  out: (n) => n === 0,
};
function update() {
  const terms = $("input").value.toLowerCase().trim().split(/\s+/);
  const visible = items.filter(
    (i) =>
      (active === "All products" || active === i.category) &&
      levels[$("#stock").value](i.stock) &&
      terms.every((t) => i.search.includes(t)),
  );
  const compare = sorters[$("#order").value];
  if (compare) visible.sort(compare);
  $("#grid").replaceChildren(...visible.map((i) => i.card));
  $("output").textContent =
    visible.length + (visible.length === 1 ? " result" : " results");
  $("#empty").hidden = visible.length > 0;
  for (const button of $("#categories").children)
    button.setAttribute("aria-pressed", button.textContent === active);
}
for (const category of new Set([active, ...items.map((i) => i.category)])) {
  const button = document.createElement("button");
  button.textContent = category;
  button.onclick = () => {
    active = category;
    update();
  };
  $("#categories").append(button);
}
form.onsubmit = (e) => e.preventDefault();
form.oninput = update;
$("#reset").onclick = () => {
  form.reset();
  active = "All products";
  update();
  $("input").focus();
};
update();
