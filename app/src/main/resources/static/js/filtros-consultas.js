
document.addEventListener("DOMContentLoaded", () => {

  const busca = document.getElementById("buscaConsulta");
  const data = document.getElementById("filtroData");
  const status = document.getElementById("filtroStatus");
  const limpar = document.getElementById("limparFiltros");
  const total = document.getElementById("totalConsultas");

  const linhas = Array.from(
    document.querySelectorAll(".table-container tbody tr")
  ).filter(linha => linha.cells.length === 6);

  function normalizar(texto) {
    return texto.normalize("NFD")
      .replace(/\p{Diacritic}/gu, "")
      .toLowerCase()
      .trim();
  }

  function filtrar() {
    const termo = normalizar(busca.value);
    let quantidade = 0;

    linhas.forEach(linha => {
      const paciente = normalizar(linha.cells[1].textContent);
      const medico = normalizar(linha.cells[2].textContent);
      const dataConsulta = linha.cells[3].textContent.trim();
      const statusConsulta = linha.cells[4].textContent.trim();

      const correspondeBusca =
        paciente.includes(termo) || medico.includes(termo);

      const correspondeData =
        dataConsulta.split(" ")[0].includes(data.value.trim());

      const correspondeStatus =
        !status.value || statusConsulta === status.value;

      const visivel =
        correspondeBusca &&
        correspondeData &&
        correspondeStatus;

      linha.classList.toggle("consulta-filtrada", !visivel);

      if (visivel) quantidade++;
    });

    total.textContent =
      quantidade + " de " + linhas.length + " consultas";

    if (quantidade === 0) {
      total.textContent = "Nenhuma consulta encontrada.";
    }
  }

  busca.addEventListener("input", filtrar);
  data.addEventListener("input", filtrar);
  status.addEventListener("change", filtrar);

  limpar.addEventListener("click", () => {
    busca.value = "";
    data.value = "";
    status.value = "";
    filtrar();
  });

  filtrar();
});
