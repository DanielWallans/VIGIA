// O movimento faz parte do painel e comeca ligado. O botao pausa, e a escolha fica guardada
const CHAVE = 'vigia-pausado';
const botao = document.querySelector('.movimento');
const ouvintes = [];
let pausado = false;

try {
    pausado = localStorage.getItem(CHAVE) === 'sim';
} catch {
    // Navegador sem armazenamento: vale so para esta visita
}

export const temMovimento = () => !pausado;

export const aoMudarMovimento = ouvinte => ouvintes.push(ouvinte);

function aplicar() {
    document.documentElement.dataset.movimento = pausado ? 'parado' : 'ligado';
    botao.textContent = pausado ? 'Ligar movimento' : 'Pausar movimento';
    botao.hidden = false;
    ouvintes.forEach(ouvinte => ouvinte());
}

botao.addEventListener('click', () => {
    pausado = !pausado;
    try {
        localStorage.setItem(CHAVE, pausado ? 'sim' : 'nao');
    } catch {
        // Sem armazenamento, a escolha dura ate fechar a pagina
    }
    aplicar();
});
aplicar();
