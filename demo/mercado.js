'use strict';

// Precios en céntimos. La cantidad reservada nunca vuelve a restarse en la compra.
const productos = [
  ["Huerta","Naranja de mesa","Malla de 1 kg",295,12,"naranja"],
  ["Despensa","Aceite de oliva","Virgen extra · 500 ml",895,7,"aceite"],
  ["Despensa","Café de origen","Tueste medio · 250 g",850,16,"cafe"],
  ["Huerta","Tomate de rama","Selección de 500 g",320,5,"tomate"],
  ["Despensa","Miel de azahar","Tarro de 300 g",615,9,"miel"],
  ["Huerta","Peras conferencia","Bolsa de 1 kg",365,18,"pera"]
].map(([categoria, nombre, detalle, base, inicial, dibujo]) =>
  ({categoria, nombre, detalle, base, inicial, dibujo, unidades: 0, stock: inicial}));
const id = clave => document.getElementById(clave);
const formato = new Intl.NumberFormat('es-ES', {style: 'currency', currency: 'EUR'});
const euros = cantidad => formato.format(cantidad / 100);
const dialogo = document.querySelector('dialog');
const precio = p => id('promo').checked && p.categoria === 'Huerta' ? Math.round(p.base * 85 / 100) : p.base;
const seleccion = () => productos.filter(p => p.unidades > 0);
const sumar = f => seleccion().reduce((s, p) => s + f(p) * p.unidades, 0);
let categoria = 'Todo';
let recibo = 0;

function crear(tipo, texto, clase) {
  const nodo = document.createElement(tipo);
  if (texto !== undefined) nodo.textContent = texto;
  if (clase) nodo.className = clase;
  return nodo;
}

function boton(texto, etiqueta, funcion) {
  const b = crear('button', texto);
  b.setAttribute('aria-label', etiqueta);
  b.addEventListener('click', funcion);
  return b;
}

function cambiar(p, incremento, control) {
  const cantidad = p.unidades + incremento;
  if (cantidad < 0 || cantidad > p.stock) return;
  p.unidades = cantidad;
  const enCesta = dialogo.open;
  actualizar();
  const zona = enCesta ? id('lineas') : id('catalogo');
  const grupo = zona.querySelector('[data-id="' + p.dibujo + '"]');
  const controles = grupo?.querySelectorAll('button:enabled');
  const foco = controles?.[control] || controles?.[0] || zona.querySelector('button:enabled') || id('accion');
  foco.focus({preventScroll: true});
  id('estado').textContent = p.nombre + ', ' + cantidad + ' en la cesta. Total sin IVA ' + euros(sumar(precio));
}

function cantidades(p) {
  const grupo = crear('div', undefined, 'cantidad');
  const mas = boton('+', 'Añadir ' + p.nombre, () => cambiar(p, 1, 1));
  mas.disabled = p.unidades >= p.stock;
  if (p.unidades) {
    grupo.append(boton('−', 'Quitar ' + p.nombre, () => cambiar(p, -1, 0)), crear('strong', p.unidades));
  }
  grupo.append(mas);
  return grupo;
}

function actualizar() {
  id('cuenta').textContent = sumar(() => 1);
  const items = productos.filter(p => categoria === 'Todo' || categoria === p.categoria);
  id('resultados').textContent = items.length + ' productos';
  id('catalogo').replaceChildren(...items.map(p => {
    const tarjeta = crear('article');
    tarjeta.dataset.id = p.dibujo;
    const lamina = crear('div', undefined, 'lamina ' + p.dibujo);
    const img = crear('img');
    img.src = p.dibujo + '.svg';
    img.alt = '';
    lamina.append(img);
    const restante = p.stock - p.unidades;
    lamina.append(crear('small', restante ? restante + (restante === 1 ? ' disponible' : ' disponibles') : 'Agotado'));
    const datos = crear('div', undefined, 'datos');
    datos.append(crear('h2', p.nombre), crear('p', p.detalle));
    const fila = crear('div', undefined, 'fila');
    const importe = crear('strong', euros(precio(p)), 'precio');
    if (p.base !== precio(p)) importe.append(crear('s', euros(p.base)));
    fila.append(importe, cantidades(p));
    datos.append(fila);
    tarjeta.append(lamina, datos);
    return tarjeta;
  }));
  if (dialogo.open) cesta();
}

function detalle(nombre, valor, clase = '') {
  const fila = crear('div', undefined, 'fila ' + clase);
  fila.append(crear('span', nombre), crear('strong', euros(valor)));
  return fila;
}

function archivarRecibo(lineas, totales) {
  const recibos = id('recibos');
  const copia = crear('section');
  copia.append(crear('h2', id('titulo').textContent));
  // Solo se copian aspectos del pedido ya confirmado, sin enlaces ni controles de la cesta.
  for (const fila of [...lineas, ...totales]) copia.append(fila.cloneNode(true));
  recibos.prepend(copia);
  if (recibos.childElementCount > 10) recibos.lastElementChild.remove();
  id('pedidos').textContent = '(' + recibos.childElementCount + ')';
  id('historial').hidden = false;
}

function cesta() {
  const items = seleccion();
  id('titulo').textContent = 'Tu cesta';
  id('lineas').replaceChildren(...items.map(p => {
    const linea = detalle(p.nombre, precio(p) * p.unidades, 'linea');
    linea.dataset.id = p.dibujo;
    linea.append(cantidades(p));
    return linea;
  }));
  id('totales').replaceChildren();
  if (items.length === 0) {
    id('lineas').append(crear('p', 'La cesta está vacía. Elige un producto para empezar.'));
    id('accion').textContent = 'Ver productos';
    id('accion').onclick = () => dialogo.close();
    id('aviso').textContent = '';
    return;
  }
  const base = sumar(precio);
  const ahorro = sumar(p => p.base) - base;
  const iva = Math.round(base * 21 / 100);
  if (ahorro) id('totales').append(detalle('Ahorro ya aplicado', ahorro, 'ahorro'));
  id('totales').append(detalle('Subtotal', base), detalle('IVA del ejercicio (21 %)', iva), detalle('Total', base + iva, 'total'));
  id('accion').textContent = 'Simular pedido';
  id('aviso').textContent = 'Las unidades de la cesta están reservadas. La simulación no realiza cobros.';
  id('accion').onclick = () => {
    const lineas = items.map(p => detalle(p.unidades + ' × ' + p.nombre, p.unidades * precio(p)));
    const bajas = [];
    for (const p of items) {
      p.stock -= p.unidades;
      p.unidades = 0;
      if (p.stock <= 10) bajas.push(p.nombre);
    }
    const totales = [...id('totales').children];

    actualizar();
    id('titulo').textContent = 'Pedido de prueba ' + ++recibo;
    archivarRecibo(lineas, totales);
    id('lineas').replaceChildren(...lineas);
    id('totales').replaceChildren(...totales);
    id('accion').textContent = 'Seguir comprando';
    id('accion').onclick = () => dialogo.close();
    id('aviso').textContent = 'Pedido simulado sin cobro ni correo.' + (bajas.length ? ' Aviso de stock bajo para ' + bajas.join(', ') + '.' : '');
    id('accion').focus();
  };
}

for (const filtro of id('filtros').children) {
  filtro.addEventListener('click', () => {
    categoria = filtro.textContent;
    for (const b of id('filtros').children) b.setAttribute('aria-pressed', b === filtro);
    actualizar();
    id('estado').textContent = id('resultados').textContent;
  });
}
id('promo').addEventListener('change', () => {
  actualizar();
  id('estado').textContent = id('promo').checked ? 'Campaña de huerta aplicada' : 'Precios habituales';
});
id('abrir').addEventListener('click', () => { cesta(); dialogo.showModal(); });
id('cerrar').addEventListener('click', () => dialogo.close());
id('reiniciar').addEventListener('click', () => {
  productos.forEach(p => { p.stock = p.inicial; p.unidades = 0; });
  recibo = 0;
  id('recibos').replaceChildren();
  id('historial').open = false;
  id('historial').hidden = true;
  id('promo').checked = false;
  id('filtros').firstElementChild.click();
  id('estado').textContent = 'Demo reiniciada';
});
actualizar();
