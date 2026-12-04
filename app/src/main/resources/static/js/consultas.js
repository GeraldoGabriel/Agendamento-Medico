
document.addEventListener("DOMContentLoaded", () => {
  const medico = document.getElementById("idMedico");
  const data = document.getElementById("dataConsulta");
  const horario = document.getElementById("horarioConsulta");
  const campo = document.getElementById("dataHoraConsulta");

  if (!medico || !data || !horario || !campo) return;

  const valorOriginal = campo.value;
  const medicoOriginal = medico.value;
  const dataOriginal = valorOriginal.slice(0, 10);
  const horaOriginal = valorOriginal.slice(11, 16);
  const hoje = new Date();
  const ano = hoje.getFullYear();
  const mes = String(hoje.getMonth() + 1).padStart(2, "0");
  const dia = String(hoje.getDate()).padStart(2, "0");

  if (!campo.value) {
    data.min = `${ano}-${mes}-${dia}`;
  }



  let requisicao = 0;

  function atualizarCampo() {
    campo.value = data.value && horario.value
      ? `${data.value}T${horario.value}`
      : "";
  }

  function mensagem(texto) {
    horario.replaceChildren(new Option(texto, ""));
  }

  async function carregarHorarios() {
    const atual = ++requisicao;

    campo.value = "";
    horario.disabled = true;

    if (!medico.value || !data.value) {
      mensagem("Selecione o médico e a data");
      return;
    }

    mensagem("Carregando horários...");

    try {
      const url = new URL(horario.dataset.url, location.origin);

      url.searchParams.set("idMedico", medico.value);
      url.searchParams.set("data", data.value);

      const resposta = await fetch(url);

      if (!resposta.ok) {
        throw new Error("Falha na requisição");
      }

      let horarios = await resposta.json();

      if (atual !== requisicao) return;

      const manterOriginal =
        valorOriginal &&
          medico.value === medicoOriginal &&
          data.value === dataOriginal;

      if (manterOriginal) {
        horarios = [...new Set([...horarios, horaOriginal])].sort();
      }

      if (horarios.length === 0) {
        mensagem("Nenhum horário disponível");
        return;
      }

      mensagem("Selecione um horário");

      horarios.forEach(hora => {
        horario.add(new Option(hora, hora));
      });

      horario.disabled = false;

      if (manterOriginal) {
        horario.value = horaOriginal;
      }

      atualizarCampo();

    } catch (erro) {
      if (atual !== requisicao) return;

      mensagem("Erro ao carregar horários");
      console.error(erro);
    }
  }

  medico.addEventListener("change", carregarHorarios);
  data.addEventListener("change", carregarHorarios);
  horario.addEventListener("change", atualizarCampo);

  campo.form.addEventListener("submit", evento => {
    if (!campo.value) {
      evento.preventDefault();
      alert("Selecione um horário disponível.");
    }
  });

  if (valorOriginal) {
    data.value = dataOriginal;
  }

  carregarHorarios();
});


