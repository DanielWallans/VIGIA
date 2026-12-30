const raiz = document.documentElement;

export const temIntroducao = () => raiz.dataset.abertura === 'fechada';

export function revelar() {
    if (!temIntroducao()) return;
    raiz.dataset.abertura = 'revelando';
    setTimeout(() => { delete raiz.dataset.abertura; }, 1200);
}

/** Qualquer clique ou tecla adianta a introducao. */
export function permitirPular(pular) {
    addEventListener('pointerdown', pular, { once: true });
    addEventListener('keydown', pular, { once: true });
}
