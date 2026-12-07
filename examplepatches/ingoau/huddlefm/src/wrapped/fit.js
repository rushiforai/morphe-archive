// Sizes each .fit element so it fills its box exactly (big type is fitted to the frame width).
function fitAll(root) {
  root.querySelectorAll(".fit").forEach((el) => {
    const box = el.parentElement;
    el.style.fontSize = "100px";
    const w = el.getBoundingClientRect().width,
      target = box.getBoundingClientRect().width;
    if (!w || !target) return;
    const max =
      parseFloat(getComputedStyle(box.closest(".frame")).height) * 0.26;
    el.style.fontSize = Math.min(max, ((100 * target) / w) * 0.995) + "px";
  });
}
