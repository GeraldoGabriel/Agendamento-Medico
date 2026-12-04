
document.addEventListener("DOMContentLoaded", () => {

  const busca = document.getElementById("buscaCadastro");
  const dia = document.getElementById("filtroDia");
  const total = document.getElementById("totalCadastros");
  const limpar = document.getElementById("limparCadastro");

  const tabela = document.querySelector(".table-container table");

  if (!busca || !total || !limpar || !tabela) return;

  const linhas = Array.from(
    tabela.querySelectorAll("tbody tr")
  ).filter(linha => linha.cells.length > 1);

  const colunas = Array.from(
    tabela.querySelectorAll("thead th")
  );

  function normalizar(texto) {
    return texto.normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .toLowerCase()
      .trim();
  }

  function filtrar() {
    const termo = normalizar(busca.value);
    let quantidade = 0;

    linhas.forEach(linha => {

      const texto = dia
        ? normalizar(linha.cells[1].textContent)
        : normalizar(
            Array.from(linha.cells)
              .filter((celula, i) =>
                normalizar(colunas[i]?.textContent || "") !== "acoes")
              .map(celula => celula.textContent)
              .join(" ")
          );

      const correspondeBusca = texto.includes(termo);

      const correspondeDia =
        !dia ||
        !dia.value ||
        normalizar(linha.cells[2].textContent) ===
          normalizar(dia.value);

      const visivel = correspondeBusca && correspondeDia;

      linha.classList.toggle(
        "consulta-filtrada", !visivel
      );

      if (visivel) quantidade++;
    });

    total.textContent = quantidade
      ? quantidade + " de " + linhas.length + " registros"
      : "Nenhum registro encontrado.";
  }

  busca.addEventListener("input", filtrar);

  if (dia) {
    dia.addEventListener("change", filtrar);
  }

  limpar.addEventListener("click", () => {
    busca.value = "";

    if (dia) dia.value = "";

    filtrar();
  });

  filtrar();
});
