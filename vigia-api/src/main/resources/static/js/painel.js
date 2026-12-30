import { revelar } from './introducao.js';
import { temMovimento } from './movimento.js';

const INTERVALO = 10_000;

const canvas = document.querySelector('.lente');
const legenda = document.querySelector('.legenda');
const recado = document.querySelector('.recado');
const main = document.querySelector('main');
const topo = [...document.querySelectorAll('.projetos, .modo')];

let lente = null;
let nomes = [];
let ocupado = false;
// O codigo CSRF muda a cada resposta e nao conta como novidade
const semCodigo = html => html.replace(/name="_csrf" value="[^"]*"/g, '');
let ultimaVersao = semCodigo(main.innerHTML);
const versoesDoTopo = topo.map(parte => semCodigo(parte.innerHTML));

/** Sem placa de video ou WebGL, o painel continua funcionando sem a cena. */
async function ligarLente() {
    try {
        const { criarLente } = await import('./lente.js');
        lente = criarLente(canvas, { aprendendo: document.body.dataset.modo === 'aprendendo' });
        lerPagina();
    } catch (erro) {
        console.warn('Cena 3D indisponivel', erro);
        revelar();
    }
}

function lerPagina() {
    const bibliotecas = [...main.querySelectorAll('.biblioteca')];
    nomes = bibliotecas.map(biblioteca => biblioteca.dataset.nome);
    lente?.definir(bibliotecas.map(biblioteca => ({ alerta: biblioteca.dataset.alerta === 'true' })));
    acompanharLeitura();
}

/** A lente gira para a biblioteca que esta na altura dos olhos de quem le. */
let agendado = 0;
function acompanharLeitura() {
    agendado ||= requestAnimationFrame(() => {
        agendado = 0;
        const altura = innerHeight * 0.55;
        let melhor = null;
        let menor = innerHeight * 0.45;
        for (const item of main.querySelectorAll('[data-nome]')) {
            const area = item.getBoundingClientRect();
            const distancia = altura < area.top ? area.top - altura : Math.max(0, altura - area.bottom);
            if (distancia < menor) {
                menor = distancia;
                melhor = item;
            }
        }
        for (const item of main.querySelectorAll('.lida')) item.classList.toggle('lida', item === melhor);
        melhor?.classList.add('lida');
        const indice = melhor ? nomes.indexOf(melhor.dataset.nome) : -1;
        lente?.olhar(indice < 0 ? null : indice);
    });
}

/** Troca so o conteudo, para a cena continuar viva e mostrar a mudanca acontecendo. */
async function atualizar(resposta) {
    if (new URL(resposta.url).pathname === '/entrar') {
        location.assign('/entrar');
        return;
    }
    if (!resposta.ok) throw new Error('codigo ' + resposta.status);
    const nova = new DOMParser().parseFromString(await resposta.text(), 'text/html');
    const mensagem = nova.querySelector('.recado').textContent.trim();
    if (mensagem) avisar(mensagem);

    atualizarTopo(nova);
    const conteudo = nova.querySelector('main');
    const versao = semCodigo(conteudo.innerHTML);
    if (versao === ultimaVersao) return;

    const abertas = new Set([...main.querySelectorAll('details[open]')].map(item => item.dataset.nome));
    const fechadas = new Set([...main.querySelectorAll('details:not([open])')].map(item => item.dataset.nome));
    const foco = main.contains(document.activeElement) ? document.activeElement.id : '';
    const trocar = () => {
        ultimaVersao = versao;
        for (const item of conteudo.querySelectorAll('details')) {
            if (abertas.has(item.dataset.nome)) item.open = true;
            if (fechadas.has(item.dataset.nome) && item.dataset.alerta !== 'true') item.open = false;
        }
        main.replaceChildren(...conteudo.childNodes);
        lerPagina();
        if (foco) document.getElementById(foco)?.focus({ preventScroll: true });
    };
    if (document.startViewTransition && temMovimento()) {
        await document.startViewTransition(trocar).updateCallbackDone;
    } else {
        trocar();
    }
}

/** Projeto, modo e contagem de alertas mudam sem recarregar: a lente so troca de movimento. */
function atualizarTopo(nova) {
    document.title = nova.title;
    const { modo, projeto } = nova.body.dataset;
    document.body.dataset.modo = modo;
    if (projeto) document.body.dataset.projeto = projeto;
    lente?.aprender(modo === 'aprendendo');

    nova.querySelectorAll('.projetos, .modo').forEach((parte, i) => {
        const versao = semCodigo(parte.innerHTML);
        // Com a lista aberta, a troca espera para nao fechar na mao de quem esta escolhendo
        if (versao === versoesDoTopo[i] || topo[i].querySelector('details[open]')) return;
        versoesDoTopo[i] = versao;
        const foco = topo[i].contains(document.activeElement) ? document.activeElement.id : '';
        topo[i].replaceChildren(...parte.childNodes);
        if (foco) document.getElementById(foco)?.focus({ preventScroll: true });
    });
}

let apagar;
function avisar(texto) {
    recado.textContent = texto;
    clearTimeout(apagar);
    apagar = setTimeout(() => { recado.textContent = ''; }, 7000);
}

document.addEventListener('submit', async evento => {
    if (!evento.target.closest('main, .modo')) return;
    evento.preventDefault();
    const formulario = evento.target;
    const botao = formulario.querySelector('button');
    if (botao.disabled) return;
    botao.disabled = true;
    // Um clique no meio da atualizacao automatica espera a vez, em vez de se perder
    while (ocupado) await new Promise(pronto => setTimeout(pronto, 50));
    ocupado = true;
    try {
        await atualizar(await fetch(formulario.action, {
            method: 'POST', body: new URLSearchParams(new FormData(formulario)), headers: { Accept: 'text/html' },
        }));
        botao.disabled = false;
        if (!document.activeElement || document.activeElement === document.body) main.focus({ preventScroll: true });
    } catch {
        botao.disabled = false;
        avisar('Não deu certo. Confira se a API está ligada e tente de novo.');
    } finally {
        ocupado = false;
    }
});

function enderecoDoProjeto() {
    const { projeto } = document.body.dataset;
    return projeto ? '/?projeto=' + encodeURIComponent(projeto) : '/';
}

document.addEventListener('click', evento => {
    const lista = document.querySelector('.projetos details[open]');
    if (lista && !lista.contains(evento.target)) lista.open = false;
});
document.addEventListener('keydown', evento => {
    const lista = document.querySelector('.projetos details[open]');
    if (evento.key !== 'Escape' || !lista) return;
    lista.open = false;
    lista.querySelector('summary').focus();
});

let semApi = false;
setInterval(async () => {
    if (document.hidden || ocupado) return;
    ocupado = true;
    try {
        await atualizar(await fetch(enderecoDoProjeto(), { headers: { Accept: 'text/html' } }));
        if (semApi) avisar('A API voltou.');
        semApi = false;
    } catch {
        if (!semApi) avisar('Sem resposta da API. Tentando de novo.');
        semApi = true;
    } finally {
        ocupado = false;
    }
}, INTERVALO);

let destacada = null;
function destacar(indice, evento) {
    destacada = indice;
    canvas.style.cursor = indice === null ? '' : 'pointer';
    legenda.hidden = indice === null;
    if (indice !== null) {
        legenda.textContent = nomes[indice];
        legenda.style.translate = `${evento.clientX}px ${evento.clientY}px`;
    }
}
canvas.addEventListener('pointermove', evento => destacar(lente?.apontada(evento) ?? null, evento));
canvas.addEventListener('pointerleave', () => destacar(null));
canvas.addEventListener('click', evento => {
    // As laminas se mexem: vale a biblioteca que a etiqueta mostrava
    const indice = destacada ?? lente?.apontada(evento) ?? null;
    destacar(null);
    const biblioteca = indice === null ? null : main.querySelectorAll('.biblioteca')[indice];
    if (biblioteca) {
        biblioteca.open = true;
        biblioteca.scrollIntoView({ block: 'center' });
    }
});

addEventListener('scroll', acompanharLeitura, { passive: true });
addEventListener('resize', acompanharLeitura);
if (recado.textContent.trim()) avisar(recado.textContent.trim());
ligarLente();
