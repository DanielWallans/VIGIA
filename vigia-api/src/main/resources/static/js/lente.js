import * as THREE from './three/three.module.js';
import { permitirPular, revelar, temIntroducao } from './introducao.js';
import { aoMudarMovimento, temMovimento } from './movimento.js';

const VOLTA = Math.PI * 2;
const LAMINAS = 96;
const RAIO = 1.55;
const COMPRIMENTO = 1;
const INTRODUCAO = 2.6;
// Quantas laminas de cada lado acompanham a que esta sob o mouse
const VIZINHAS = 0.9;
const ESCURO = matchMedia('(prefers-color-scheme: dark)');

/**
 * A lente do Vigia: um anel de laminas em que cada biblioteca ocupa um setor.
 * Setores em alerta saem do anel. No modo vigiando, uma onda da a volta, como uma ronda.
 */
export function criarLente(canvas, { aprendendo = false } = {}) {
    const render = new THREE.WebGLRenderer({ canvas, antialias: true, alpha: true });
    render.toneMapping = THREE.NeutralToneMapping;
    render.shadowMap.enabled = true;

    const cena = new THREE.Scene();
    cena.environment = criarEstudio(render);
    const camera = new THREE.PerspectiveCamera(28, 1, 0.1, 50);
    camera.position.z = 11;

    const luz = new THREE.DirectionalLight('#ffffff', 2.2);
    luz.position.set(-4, 6, 7);
    luz.castShadow = true;
    luz.shadow.mapSize.set(2048, 2048);
    luz.shadow.radius = 5;
    luz.shadow.normalBias = 0.02;
    Object.assign(luz.shadow.camera, { left: -4, right: 4, top: 4, bottom: -4, near: 1, far: 20 });

    const suporte = new THREE.Group();
    const anel = new THREE.Group();
    suporte.add(anel);
    cena.add(suporte, luz, luz.target);

    const material = new THREE.MeshPhysicalMaterial({ roughness: 0.38, clearcoat: 0.5, clearcoatRoughness: 0.35 });
    const cores = { normal: new THREE.Color(), alerta: new THREE.Color(), mistura: new THREE.Color() };

    let malha;
    let laminas = [];
    let setores = [];
    let escolhido = null;
    let fechada = false;
    let toque = null;
    // Vai de 0 a 1: as laminas nascem no centro da tela e depois a lente vai para o lugar
    let introducao = temIntroducao() ? 0 : 1;
    let pressa = 1;
    let abertura = temMovimento() && introducao === 1 ? 0 : 1;
    const lugar = { x: 0, escala: 1 };
    let giro = 0;
    let anterior = performance.now();
    const ponteiro = { x: 0, y: 0 };
    const matriz = new THREE.Matrix4();
    const parte = new THREE.Matrix4();
    const mira = new THREE.Raycaster();

    // Um anel liso e invisivel recebe o mouse: as laminas se mexem, e mirar nelas faria o toque tremer
    // Achatado e um pouco maior que a lente, para as pontas tambem responderem
    const alcance = new THREE.Mesh(new THREE.TorusGeometry(1.6, 0.85, 12, 64));
    alcance.scale.z = 0.5;
    alcance.visible = false;
    anel.add(alcance);

    function montar(total) {
        if (malha?.count === total) return;
        if (malha) {
            anel.remove(malha);
            malha.geometry.dispose();
            malha.dispose();
        }
        malha = new THREE.InstancedMesh(criarLamina(LAMINAS / total), material, total);
        malha.castShadow = malha.receiveShadow = true;
        malha.frustumCulled = false;
        malha.boundingSphere = new THREE.Sphere(new THREE.Vector3(), 4);
        laminas = Array.from({ length: total }, () => ({ saida: 0, torcao: 0, cor: 0, toque: 0, impulso: 0, setor: -1 }));
        anel.add(malha);
    }

    /** Recebe uma lista de { alerta } na mesma ordem em que aparece na pagina. */
    function definir(bibliotecas) {
        const total = Math.min(Math.max(LAMINAS, bibliotecas.length), 360);
        montar(total);
        setores = bibliotecas;
        laminas.forEach((lamina, i) => {
            lamina.setor = bibliotecas.length ? Math.floor(i * bibliotecas.length / total) : -1;
        });
        if (escolhido >= bibliotecas.length) escolhido = null;
        pedirQuadro();
    }

    function pintar() {
        const estilo = getComputedStyle(document.documentElement);
        cores.normal.set(estilo.getPropertyValue('--lamina').trim());
        cores.alerta.set(estilo.getPropertyValue('--sinal').trim());
        pedirQuadro();
    }

    function ajustar() {
        const { clientWidth: largura, clientHeight: altura } = canvas;
        if (!largura || !altura) return;
        render.setPixelRatio(Math.min(devicePixelRatio, 2));
        render.setSize(largura, altura, false);
        camera.aspect = largura / altura;
        camera.updateProjectionMatrix();
        const meiaLargura = camera.position.z * Math.tan(THREE.MathUtils.degToRad(14)) * camera.aspect;
        const aoLado = canvas.dataset.lado === 'direita' && matchMedia('(min-width: 56rem)').matches;
        lugar.x = aoLado ? meiaLargura * 0.53 : 0;
        lugar.escala = Math.min(1, meiaLargura * (aoLado ? 0.47 : 0.9) / 2.4);
        pedirQuadro();
    }

    function mover(agora) {
        const parado = !temMovimento();
        const decorrido = (agora - anterior) / 1000;
        const passo = Math.min(decorrido, 0.05);
        if (introducao < 1) {
            introducao = parado ? 1 : Math.min(1, introducao + Math.min(decorrido, 0.25) * pressa / INTRODUCAO);
            if (introducao > 0.68) revelar();
        }
        const chegada = entre(0.5, 1, introducao);
        const suave = velocidade => parado ? 1 : 1 - Math.exp(-passo * velocidade);
        const tempo = parado ? 0 : agora / 1000;
        anterior = agora;

        abertura += ((fechada ? 0 : 1) - abertura) * suave(fechada ? 5 : 2.2);

        // O setor escolhido gira ate apontar para o texto, a esquerda
        if (escolhido !== null) {
            const alvo = Math.PI - (escolhido + 0.5) / setores.length * VOLTA;
            giro += Math.atan2(Math.sin(alvo - giro), Math.cos(alvo - giro)) * suave(3);
        } else if (!parado) {
            giro += passo * 0.12;
        }
        anel.rotation.z = giro;
        suporte.position.x = lugar.x * chegada;
        suporte.scale.setScalar(lugar.escala * (1 + (1 - chegada) * 0.12));
        suporte.rotation.x += (-0.5 * chegada + Math.sin(tempo * 0.5) * 0.09 + ponteiro.y * 0.16 - suporte.rotation.x) * suave(3);
        suporte.rotation.y += (0.42 * chegada + Math.sin(tempo * 0.37) * 0.12 + ponteiro.x * 0.22 - suporte.rotation.y) * suave(3);

        anel.updateWorldMatrix(true, true);
        const tocada = toque && anguloTocado(toque);
        laminas.forEach((lamina, i) => {
            const angulo = i / laminas.length * VOLTA;
            tocar(lamina, angulo, tocada, passo, parado);
            const setor = setores[lamina.setor];
            let saida = 0;
            let torcao = 0.5;
            if (aprendendo) {
                const onda = Math.sin(angulo * 3 + tempo * 1.2) * Math.sin(angulo * 2 - tempo * 0.8);
                torcao += onda * 0.65;
                saida += onda * 0.16;
            } else if (!parado) {
                const distancia = Math.atan2(Math.sin(angulo - tempo * 1.1), Math.cos(angulo - tempo * 1.1));
                const ronda = Math.exp(-distancia * distancia * 9);
                torcao += ronda * 0.9;
                saida += ronda * 0.18;
            }
            if (setor?.alerta) {
                saida += 0.5 + Math.sin(angulo * 9 + tempo * 1.6) * 0.07;
                torcao -= 0.12;
            }

            lamina.saida += (saida - lamina.saida) * suave(5);
            lamina.torcao += (torcao - lamina.torcao) * suave(5);
            lamina.cor += ((setor?.alerta ? 1 : 0) - lamina.cor) * suave(4);

            // Na introducao, uma lamina de cada vez, como um ponteiro dando a volta
            const inicio = i / laminas.length * 0.5;
            const nascida = Math.max(entre(inicio, inicio + 0.2, introducao), 0.001);
            const fecho = 1 - abertura;
            const raio = (RAIO + lamina.saida + lamina.toque * 0.42) * nascida;
            const respiro = fecho * 0.3 * Math.sin(angulo * 4 + tempo * 1.8);
            matriz.makeRotationZ(angulo + fecho * 1.1 - (1 - nascida) * 0.9);
            matriz.multiply(parte.makeTranslation(raio, 0, 0));
            matriz.multiply(parte.makeRotationX(lamina.torcao + fecho * 0.15 + respiro - lamina.toque * 0.22));
            matriz.multiply(parte.makeScale(nascida, nascida, nascida));
            malha.setMatrixAt(i, matriz);
            malha.setColorAt(i, cores.mistura.copy(cores.normal).lerp(cores.alerta, lamina.cor));
        });
        malha.instanceMatrix.needsUpdate = true;
        malha.instanceColor.needsUpdate = true;
    }

    /** Mola sem ricochete: sobe macio sob o mouse e desce mais devagar, deixando um rastro. */
    function tocar(lamina, angulo, tocada, passo, parado) {
        let alvo = 0;
        if (tocada !== null) {
            const distancia = Math.atan2(Math.sin(angulo - tocada), Math.cos(angulo - tocada));
            const laminasAteAqui = distancia / VOLTA * laminas.length;
            alvo = Math.exp(-(laminasAteAqui ** 2) / (2 * VIZINHAS ** 2));
        }
        if (parado) {
            lamina.toque = alvo;
            return;
        }
        const rapidez = alvo > lamina.toque ? 9 : 3.2;
        lamina.impulso += ((alvo - lamina.toque) * rapidez * rapidez - lamina.impulso * 2 * rapidez) * passo;
        lamina.toque += lamina.impulso * passo;
    }

    let quadro = 0;

    function desenhar(agora) {
        quadro = 0;
        if (document.hidden || !malha) return;
        mover(agora);
        render.render(cena, camera);
        if (temMovimento()) pedirQuadro();
    }

    function pedirQuadro() {
        quadro ||= requestAnimationFrame(desenhar);
    }

    /** Angulo do anel que esta sob o ponteiro, ou null se ele estiver fora. */
    function anguloTocado(ponto) {
        mira.setFromCamera(ponto, camera);
        const encontro = mira.intersectObject(alcance)[0];
        if (!encontro) return null;
        const local = anel.worldToLocal(encontro.point);
        return Math.atan2(local.y, local.x);
    }

    function posicaoNaCena(evento) {
        const area = canvas.getBoundingClientRect();
        return new THREE.Vector2(
            (evento.clientX - area.left) / area.width * 2 - 1,
            1 - (evento.clientY - area.top) / area.height * 2);
    }

    /** Devolve o numero da biblioteca que esta sob o ponteiro, ou null. */
    function apontada(evento) {
        const angulo = anguloTocado(posicaoNaCena(evento));
        if (angulo === null) return null;
        const volta = (angulo / VOLTA + 1) % 1;
        const setor = laminas[Math.round(volta * laminas.length) % laminas.length].setor;
        return setor < 0 ? null : setor;
    }

    canvas.addEventListener('pointermove', evento => {
        toque = posicaoNaCena(evento);
        pedirQuadro();
    });
    canvas.addEventListener('pointerleave', () => {
        toque = null;
        pedirQuadro();
    });

    addEventListener('pointermove', evento => {
        ponteiro.x = evento.clientX / innerWidth * 2 - 1;
        ponteiro.y = evento.clientY / innerHeight * 2 - 1;
    }, { passive: true });
    document.addEventListener('visibilitychange', () => {
        anterior = performance.now();
        pedirQuadro();
    });
    ESCURO.addEventListener('change', pintar);
    aoMudarMovimento(pedirQuadro);
    new ResizeObserver(ajustar).observe(canvas);

    if (introducao === 1) suporte.rotation.set(-0.5, 0.42, 0);
    else permitirPular(() => { pressa = 5; });
    definir([]);
    pintar();
    ajustar();

    return {
        definir,
        apontada,
        olhar(indice) { escolhido = indice; pedirQuadro(); },
        fechar(valor) { fechada = valor; pedirQuadro(); },
        aprender(valor) { aprendendo = valor; pedirQuadro(); },
    };
}

/** Vai de 0 a 1 com suavidade enquanto o valor passa de um ponto ao outro. */
function entre(inicio, fim, valor) {
    return THREE.MathUtils.smootherstep(valor, inicio, fim);
}

/** Placa fina, com cantos redondos e um pouco mais estreita na ponta de dentro. */
function criarLamina(largura) {
    const meio = COMPRIMENTO / 2;
    const dentro = 0.42;
    const fora = 0.68;
    const canto = 0.12;
    const forma = new THREE.Shape();
    forma.moveTo(-meio + canto, -dentro);
    forma.lineTo(meio - canto, -fora);
    forma.quadraticCurveTo(meio, -fora, meio, -fora + canto);
    forma.lineTo(meio, fora - canto);
    forma.quadraticCurveTo(meio, fora, meio - canto, fora);
    forma.lineTo(-meio + canto, dentro);
    forma.quadraticCurveTo(-meio, dentro, -meio, dentro - canto);
    forma.lineTo(-meio, -dentro + canto);
    forma.quadraticCurveTo(-meio, -dentro, -meio + canto, -dentro);
    const placa = new THREE.ExtrudeGeometry(forma, {
        depth: 0.022 * largura, bevelEnabled: true, bevelSize: 0.012, bevelThickness: 0.01 * largura,
        bevelSegments: 3, curveSegments: 8,
    });
    placa.center();
    placa.rotateX(Math.PI / 2);
    return placa;
}

/** Um pequeno estudio de fotografia, com paineis de luz, para os reflexos das laminas. */
function criarEstudio(render) {
    const estudio = new THREE.Scene();
    const parede = new THREE.Mesh(new THREE.SphereGeometry(20, 32, 16),
        new THREE.MeshBasicMaterial({ color: new THREE.Color(0.42, 0.44, 0.48), side: THREE.BackSide }));
    estudio.add(parede);
    const painel = (intensidade, x, y, z, largura, altura) => {
        const luz = new THREE.Mesh(new THREE.PlaneGeometry(largura, altura),
            new THREE.MeshBasicMaterial({ color: new THREE.Color().setScalar(intensidade), side: THREE.DoubleSide }));
        luz.position.set(x, y, z);
        luz.lookAt(0, 0, 0);
        estudio.add(luz);
    };
    painel(6, -8, 7, 6, 8, 5);
    painel(3, 10, 1, 4, 2, 12);
    painel(0.05, 0, -10, 2, 16, 8);
    const gerador = new THREE.PMREMGenerator(render);
    const reflexos = gerador.fromScene(estudio, 0.03).texture;
    gerador.dispose();
    return reflexos;
}
