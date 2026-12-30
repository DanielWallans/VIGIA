import { revelar } from './introducao.js';
import { temMovimento } from './movimento.js';

const INTERVALO = 10_000;

const canvas = document.querySelector('.lente');
const legenda = document.querySelector('.legenda');
const recado = document.querySelector('.recado');
const main = document.querySelector('main');

let lente = null;
let nomes = [];
let ocupado = false;
let ultimaVersao = main.innerHTML;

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
    if (nova.body.dataset.modo !== document.body.dataset.modo) {
        location.reload();
        return;
    }
    const mensagem = nova.querySelector('.recado').textContent.trim();
    if (mensagem) avisar(mensagem);

    // O codigo CSRF muda a cada resposta e nao conta como novidade
    const conteudo = nova.querySelector('main');
    const semCodigo = html => html.replace(/name="_csrf" value="[^"]*"/g, '');
    if (semCodigo(conteudo.innerHTML) === semCodigo(ultimaVersao)) return;

    const abertas = new Set([...main.querySelectorAll('details[open]')].map(item => item.dataset.nome));
    const fechadas = new Set([...main.querySelectorAll('details:not([open])')].map(item => item.dataset.nome));
    const foco = main.contains(document.activeElement) ? document.activeElement.id : '';
    const trocar = () => {
        ultimaVersao = conteudo.innerHTML;
        for (const item of conteudo.querySelectorAll('details')) {
            if (abertas.has(item.dataset.nome)) item.open = true;
            if (fechadas.has(item.dataset.nome) && item.dataset.alerta !== 'true') item.open = false;
        }
        main.replaceChildren(...conteudo.childNodes);
        document.title = nova.title;
        lerPagina();
        if (foco) document.getElementById(foco)?.focus({ preventScroll: true });
    };
    if (document.startViewTransition && temMovimento()) {
        await document.startViewTransition(trocar).updateCallbackDone;
    } else {
        trocar();
    }
}

let apagar;
function avisar(texto) {
    recado.textContent = texto;
    clearTimeout(apagar);
    apagar = setTimeout(() => { recado.textContent = ''; }, 7000);
}

main.addEventListener('submit', async evento => {
    evento.preventDefault();
    if (ocupado) return;
    ocupado = true;
    const formulario = evento.target;
    const botao = formulario.querySelector('button');
    botao.disabled = true;
    try {
        await atualizar(await fetch(formulario.action, {
            method: 'POST', body: new URLSearchParams(new FormData(formulario)), headers: { Accept: 'text/html' },
        }));
        if (!document.activeElement || document.activeElement === document.body) main.focus({ preventScroll: true });
    } catch {
        botao.disabled = false;
        avisar('Não foi possível aprovar. Confira se a API está ligada e tente de novo.');
    } finally {
        ocupado = false;
    }
});

let semApi = false;
setInterval(async () => {
    if (document.hidden || ocupado) return;
    ocupado = true;
    try {
        await atualizar(await fetch('/', { headers: { Accept: 'text/html' } }));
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
    lente?.destacar(indice);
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
