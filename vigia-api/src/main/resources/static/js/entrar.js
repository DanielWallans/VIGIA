import { revelar } from './introducao.js';
import './movimento.js';

const senha = document.getElementById('password');
const botao = senha.form.querySelector('[type="submit"]');

// Um clique duplo mandaria o login duas vezes
senha.form.addEventListener('submit', () => { botao.disabled = true; });
addEventListener('pageshow', () => { botao.disabled = false; });

try {
    const { criarLente } = await import('./lente.js');
    const lente = criarLente(document.querySelector('.lente'), { aprendendo: true });
    lente.definir([{ alerta: false }]);
    // As laminas se viram enquanto a senha e digitada
    senha.addEventListener('focus', () => lente.fechar(true));
    senha.addEventListener('blur', () => lente.fechar(false));
    lente.fechar(document.activeElement === senha);
} catch (erro) {
    console.warn('Cena 3D indisponivel', erro);
    revelar();
}
