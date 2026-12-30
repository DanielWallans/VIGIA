import { revelar } from './introducao.js';
import './movimento.js';

const recado = document.querySelector('.recado');
let apagar;

/** Os botoes de copiar so aparecem se o navegador deixar copiar. */
for (const botao of document.querySelectorAll('[data-copiar]')) {
    botao.hidden = !navigator.clipboard;
    botao.addEventListener('click', async () => {
        const linha = document.getElementById(botao.dataset.copiar);
        try {
            await navigator.clipboard.writeText(linha.textContent);
            recado.textContent = 'Copiado.';
        } catch {
            getSelection().selectAllChildren(linha);
            recado.textContent = 'O navegador não deixou copiar. A linha está selecionada: use Ctrl+C.';
        }
        clearTimeout(apagar);
        apagar = setTimeout(() => { recado.textContent = ''; }, 5000);
    });
}

document.getElementById('passos')?.scrollIntoView({ block: 'start' });

try {
    const { criarLente } = await import('./lente.js');
    criarLente(document.querySelector('.lente'), { aprendendo: true }).definir([{ alerta: false }]);
} catch (erro) {
    console.warn('Cena 3D indisponivel', erro);
    revelar();
}
