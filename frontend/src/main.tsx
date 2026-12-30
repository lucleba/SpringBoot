import { createRoot } from "react-dom/client";

const root = document.getElementById("root");
if (root === null) {
  throw new Error("Missing application root");
}

createRoot(root).render(
  <main>
    <h1>Nền tảng tài khoản</h1>
  </main>,
);
