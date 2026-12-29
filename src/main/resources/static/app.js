// Melhorias opcionais: sem JavaScript, todos os formulários funcionam com recarga de página.

// Formulários com data-parcial trocam só o conteúdo, sem perder a rolagem.
// A fila garante que toques rápidos em "+" sejam lançados um por vez, sem perder nenhum.
let fila = Promise.resolve();

document.addEventListener('submit', (evento) => {
    const form = evento.target;
    if (!form.matches('form[data-parcial]')) return;
    evento.preventDefault();
    const url = form.action;
    const corpo = new URLSearchParams(new FormData(form));
    fila = fila.then(() => enviar(url, corpo));
});

async function enviar(url, corpo) {
    try {
        const resposta = await fetch(url, { method: 'POST', body: corpo });
        if (new URL(resposta.url).pathname.endsWith('/entrar')) {
            location.assign(resposta.url); // a sessão terminou
            return;
        }
        const pagina = new DOMParser().parseFromString(await resposta.text(), 'text/html');
        const novo = pagina.querySelector('main');
        if (!novo) throw new Error('resposta inesperada');
        const foco = document.activeElement?.id;
        const busca = document.getElementById('busca')?.value;
        document.querySelector('main').replaceWith(novo);
        document.title = pagina.title;
        if (resposta.ok && resposta.url !== location.href) history.replaceState(null, '', resposta.url);
        const campo = document.getElementById('busca');
        if (campo && busca) {
            campo.value = busca;
            filtrar(busca);
        }
        if (foco) document.getElementById(foco)?.focus({ preventScroll: true });
        if (novo.querySelector('.mensagem.erro')) scrollTo(0, 0);
    } catch {
        const aviso = document.createElement('p');
        aviso.className = 'mensagem erro';
        aviso.textContent = 'Sem resposta do FoodDesk. Confira a conexão e veja se o lançamento entrou antes de repetir.';
        document.querySelector('.mensagens')?.replaceChildren(aviso);
        scrollTo(0, 0);
    }
}

// Busca no cardápio, ignorando acentos e maiúsculas.
const simplificar = (texto) => texto.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().trim();

function filtrar(termo) {
    const alvo = simplificar(termo);
    let achou = false;
    document.querySelectorAll('[data-grupo]').forEach((grupo) => {
        let visivel = false;
        grupo.querySelectorAll('[data-nome]').forEach((item) => {
            item.hidden = !simplificar(item.dataset.nome).includes(alvo);
            visivel ||= !item.hidden;
        });
        grupo.hidden = !visivel;
        achou ||= visivel;
    });
    document.getElementById('sem-resultado').hidden = achou;
}

document.addEventListener('input', (evento) => {
    if (evento.target.id === 'busca') filtrar(evento.target.value);
});
