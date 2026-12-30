// Segue a preferencia do sistema, ate a pessoa escolher pelo botao
const REDUZIDO = matchMedia('(prefers-reduced-motion: reduce)');
const CHAVE = 'vigia-movimento';
const botao = document.querySelector('.movimento');
const ouvintes = [];
let escolha = null;

try {
    escolha = localStorage.getItem(CHAVE);
} catch {
    // Navegador sem armazenamento: vale so para esta visita
}

export const temMovimento = () => escolha ? escolha === 'ligado' : !REDUZIDO.matches;

export const aoMudarMovimento = ouvinte => ouvintes.push(ouvinte);

function aplicar() {
    document.documentElement.dataset.movimento = temMovimento() ? 'ligado' : 'parado';
    botao.textContent = temMovimento() ? 'Pausar movimento' : 'Ligar movimento';
    botao.hidden = false;
    ouvintes.forEach(ouvinte => ouvinte());
}

botao.addEventListener('click', () => {
    escolha = temMovimento() ? 'parado' : 'ligado';
    try {
        localStorage.setItem(CHAVE, escolha);
    } catch {
        // Sem armazenamento, a escolha dura ate fechar a pagina
    }
    aplicar();
});
REDUZIDO.addEventListener('change', aplicar);
aplicar();
