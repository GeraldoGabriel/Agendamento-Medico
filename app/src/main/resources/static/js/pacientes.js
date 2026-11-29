
document.addEventListener("DOMContentLoaded", () => {
    const telefone = document.getElementById("telefone");

    if (!telefone) return;

    function formatarTelefone(valor) {
        const numeros = valor.replace(/\D/g, "").slice(0, 11);

        if (numeros.length === 0) return "";

        if (numeros.length <= 2) {
            return `(${numeros}`;
        }

        const ddd = numeros.slice(0, 2);
        const restante = numeros.slice(2);

        const tamanhoPrefixo = numeros.length > 10 ? 5 : 4;

        if (restante.length <= tamanhoPrefixo) {
            return `(${ddd}) ${restante}`;
        }

        return `(${ddd}) ${restante.slice(0, tamanhoPrefixo)}-${restante.slice(tamanhoPrefixo)}`;
    }

    telefone.addEventListener("input", () => {
        telefone.value = formatarTelefone(telefone.value);
    });

    telefone.value = formatarTelefone(telefone.value);
});

document.addEventListener("DOMContentLoaded", () => {
  const busca = document.getElementById("buscar-paciente");
  if(!busca) return;
  
  const pacientes = document.querySelectorAll(".patient-row");

  busca.addEventListener("input", () => {
    const termo = busca.value.trim().toLowerCase();

    pacientes.forEach((paciente) => {
      const nome = paciente.cells[1].textContent.toLowerCase();
      const cpf = paciente.cells[2].textContent;

      const encontrado = nome.includes(termo) || cpf.includes(termo);

      paciente.hidden = !encontrado;
    });
  });
});
