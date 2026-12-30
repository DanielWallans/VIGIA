// Roda antes da pagina aparecer, para o texto nao piscar antes da introducao
(function () {
    try {
        const escolha = localStorage.getItem('vigia-movimento');
        const parado = escolha ? escolha === 'parado' : matchMedia('(prefers-reduced-motion: reduce)').matches;
        const vista = location.pathname !== '/entrar' && sessionStorage.getItem('vigia-introducao');
        // Com ?error ou ?saiu, a pessoa ja estava usando o painel
        if (parado || vista || location.search) return;
        sessionStorage.setItem('vigia-introducao', 'vista');
    } catch {
        return;
    }
    const raiz = document.documentElement;
    raiz.dataset.abertura = 'fechada';
    // Se a cena demorar demais, o conteudo aparece mesmo assim
    setTimeout(() => { delete raiz.dataset.abertura; }, 8000);
})();
