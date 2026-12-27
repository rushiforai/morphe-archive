# Plan the motion

## 1. Describe the movement

OpenAI's GPT-6.3 Astra guide: "Describe how the animation should move. Specify that technologies like WebGL and Blender are examples, not requirements. If the model can inspect the rendered sequence, ask it to check the motion between frames."
The same guide warns against "flat 2D warping or morphing of ImageGen-generated images".

Say what moves, how far, how fast and in what order:

```text
Animate the hero. The logo rises 40px and fades in over 600ms with ease-out. Then the three cards slide in from the left, 120ms apart. WebGL and Blender are examples, not requirements: pick the simplest tool that gets this motion. Render frames at 0, 300, 600 and 900ms and check the motion between them.
```

## 2. Pick the tool

- Motion on a web page: CSS or a small animation library. frontend-app-builder: "Add motion only where it supports the design. Respect accessibility and `prefers-reduced-motion`."

## 6. Motion that helps

OpenAI's frontend blog (written for GPT-5.4): "Use motion to create presence and hierarchy, not noise." Its checklist for motion: "noticeable in a quick recording; smooth on mobile; fast and restrained; consistent across the page; removed if ornamental only".
game-studio, game-ui-frontend: "Prefer a few meaningful transitions over constant micro-animation." and "Reserve strong motion for state change, reward, danger, and onboarding."
