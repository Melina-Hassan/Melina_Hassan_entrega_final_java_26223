const API_CATEGORIAS = '/api/categorias';
const API_ARTICULOS = '/api/articulos';

let categoriasCache = [];
let articulosCache = [];

document.addEventListener('DOMContentLoaded', () => {
    cargarCategorias();
    cargarArticulos();
    actualizarCamposTipo();

    document.getElementById('form-categoria').addEventListener('submit', guardarCategoria);
    document.getElementById('form-articulo').addEventListener('submit', guardarArticulo);
});

function cambiarVista() {
    const opcion = document.getElementById('menu-navegacion').value;

    document.getElementById('vista-listar-articulos').classList.add('oculto');
    document.getElementById('vista-form-articulo').classList.add('oculto');
    document.getElementById('vista-listar-categorias').classList.add('oculto');
    document.getElementById('vista-form-categoria').classList.add('oculto');

    if (opcion === 'listar-articulos') {
        cargarArticulos();
        document.getElementById('vista-listar-articulos').classList.remove('oculto');
    } else if (opcion === 'agregar-articulo') {
        resetFormArticulo();
        document.getElementById('vista-form-articulo').classList.remove('oculto');
    } else if (opcion === 'listar-categorias') {
        cargarCategorias();
        document.getElementById('vista-listar-categorias').classList.remove('oculto');
    } else if (opcion === 'agregar-categoria') {
        resetFormCategoria();
        document.getElementById('vista-form-categoria').classList.remove('oculto');
    }
}

function irAListar(tipo) {
    document.getElementById('menu-navegacion').value = `listar-${tipo}`;
    cambiarVista();
}

function mostrarAlerta(mensaje, tipo = 'ok') {
    const alerta = document.getElementById('alerta');
    alerta.textContent = mensaje;
    alerta.className = `alerta ${tipo}`;
    setTimeout(() => alerta.classList.add('oculto'), 4000);
}

function obtenerIconoPorTipo(tipo) {
    const iconos = {
        ALIMENTICIO: '🥛',
        ELECTRONICO: '🔌',
        LIMPIEZA: '🧴',
        TEXTIL: '👕'
    };
    return iconos[tipo] || '📦';
}

function leerImagenBase64(archivo) {
    return new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(reader.result);
        reader.onerror = error => reject(error);
        reader.readAsDataURL(archivo);
    });
}

// --- CATEGORÍAS ---

async function cargarCategorias() {
    const res = await fetch(API_CATEGORIAS);
    categoriasCache = await res.json();

    const grid = document.getElementById('grid-categorias');
    const select = document.getElementById('art-categoria');
    const filtroCat = document.getElementById('filtro-categoria');

    grid.innerHTML = '';
    select.innerHTML = '<option value="">-- Seleccioná una categoría --</option>';
    if (filtroCat) {
        filtroCat.innerHTML = '<option value="">Todas las categorías</option>';
    }

    if (categoriasCache.length === 0) {
        grid.innerHTML = '<div class="vacio">No hay categorías cargadas todavía. Elegí "Agregar Categoría" en el menú superior.</div>';
    }

    categoriasCache.forEach(cat => {
        grid.innerHTML += `
            <div class="producto-card">
                <div>
                    <h3 class="producto-titulo">🏷️ ${cat.nombre}</h3>
                    <p class="producto-detalle">${cat.descripcion}</p>
                </div>
                <div class="producto-acciones">
                    <button class="btn-card-editar" onclick="editarCategoria(${cat.codigo})">Modificar</button>
                    <button class="btn-card-eliminar" onclick="eliminarCategoria(${cat.codigo})">Eliminar</button>
                </div>
            </div>
        `;
        select.innerHTML += `<option value="${cat.codigo}">${cat.nombre}</option>`;
        if (filtroCat) {
            filtroCat.innerHTML += `<option value="${cat.codigo}">${cat.nombre}</option>`;
        }
    });
}

async function guardarCategoria(e) {
    e.preventDefault();
    const codigo = document.getElementById('cat-codigo').value;
    const body = {
        nombre: document.getElementById('cat-nombre').value,
        descripcion: document.getElementById('cat-descripcion').value
    };

    const url = codigo ? `${API_CATEGORIAS}/${codigo}` : API_CATEGORIAS;
    const method = codigo ? 'PUT' : 'POST';

    const res = await fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });

    if (!res.ok) {
        const err = await res.json();
        return mostrarAlerta(err.error || 'Error al guardar categoría', 'error');
    }

    mostrarAlerta(codigo ? 'Categoría actualizada' : 'Categoría creada');
    await cargarCategorias();
    irAListar('categorias');
}

function editarCategoria(codigo) {
    const cat = categoriasCache.find(c => c.codigo === codigo);
    document.getElementById('cat-codigo').value = cat.codigo;
    document.getElementById('cat-nombre').value = cat.nombre;
    document.getElementById('cat-descripcion').value = cat.descripcion;
    document.getElementById('titulo-form-cat').textContent = 'Modificar Categoría';

    document.getElementById('vista-listar-categorias').classList.add('oculto');
    document.getElementById('vista-form-categoria').classList.remove('oculto');
}

function resetFormCategoria() {
    document.getElementById('form-categoria').reset();
    document.getElementById('cat-codigo').value = '';
    document.getElementById('titulo-form-cat').textContent = 'Nueva Categoría';
}

async function eliminarCategoria(codigo) {
    if (!confirm('¿Eliminar esta categoría?')) return;
    const res = await fetch(`${API_CATEGORIAS}/${codigo}`, { method: 'DELETE' });
    if (!res.ok) {
        const err = await res.json();
        return mostrarAlerta(err.error || 'No se pudo eliminar', 'error');
    }
    mostrarAlerta('Categoría eliminada');
    cargarCategorias();
}

// --- ARTÍCULOS ---

function actualizarCamposTipo() {
    const tipo = document.getElementById('art-tipo').value;
    document.querySelectorAll('.tipo-campo').forEach(el => el.classList.add('oculto'));

    if (tipo === 'TEXTIL') {
        document.getElementById('campo-TEXTIL-talle').classList.remove('oculto');
        document.getElementById('campo-TEXTIL-material').classList.remove('oculto');
    } else {
        document.getElementById(`campo-${tipo}`).classList.remove('oculto');
    }
}

async function cargarArticulos() {
    const res = await fetch(API_ARTICULOS);
    articulosCache = await res.json();
    filtrarArticulos();
}

function filtrarArticulos() {
    const buscador = document.getElementById('buscador-articulos');
    const filtro = document.getElementById('filtro-categoria');

    const texto = buscador ? buscador.value.toLowerCase().trim() : '';
    const catCodigo = filtro ? filtro.value : '';

    const filtrados = articulosCache.filter(art => {
        const coincideNombre = art.nombre.toLowerCase().includes(texto);
        const coincideCat = catCodigo === '' || (art.categoria && art.categoria.codigo == catCodigo);
        return coincideNombre && coincideCat;
    });

    renderizarArticulos(filtrados);
}

function renderizarArticulos(lista) {
    const grid = document.getElementById('grid-articulos');
    grid.innerHTML = '';

    if (lista.length === 0) {
        grid.innerHTML = '<div class="vacio">No se encontraron artículos con esos filtros.</div>';
        return;
    }

    lista.forEach(art => {
        const contenidoImagen = art.imagen
            ? `<img src="${art.imagen}" alt="${art.nombre}" class="img-producto">`
            : obtenerIconoPorTipo(art.tipo);

        const precioFormateado = art.precio.toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

        grid.innerHTML += `
            <div class="producto-card">
                <span class="badge-tipo">${art.tipoArticulo || art.tipo}</span>
                <div>
                    <div class="producto-imagen">${contenidoImagen}</div>
                    <div class="producto-categoria">${art.categoria ? art.categoria.nombre : 'Sin categoría'}</div>
                    <h3 class="producto-titulo">${art.nombre}</h3>
                    <div class="producto-precio">$ ${precioFormateado}</div>
                    <p class="producto-detalle">${art.detalleEspecifico || ''}</p>
                </div>
                <div class="producto-acciones">
                    <button class="btn-card-editar" onclick="editarArticulo(${art.codigo})">Modificar</button>
                    <button class="btn-card-eliminar" onclick="eliminarArticulo(${art.codigo})">Eliminar</button>
                </div>
            </div>
        `;
    });
}

async function guardarArticulo(e) {
    e.preventDefault();
    const codigo = document.getElementById('art-codigo').value;
    const tipo = document.getElementById('art-tipo').value;

    const body = {
        tipo,
        nombre: document.getElementById('art-nombre').value,
        precio: parseFloat(document.getElementById('art-precio').value),
        categoria: { codigo: parseInt(document.getElementById('art-categoria').value) }
    };

    if (tipo === 'ALIMENTICIO') body.fechaCaducidad = document.getElementById('art-fecha').value;
    if (tipo === 'ELECTRONICO') body.garantiaMeses = parseInt(document.getElementById('art-garantia').value || 0);
    if (tipo === 'LIMPIEZA') body.volumenLitros = parseFloat(document.getElementById('art-volumen').value || 0);
    if (tipo === 'TEXTIL') {
        body.talle = document.getElementById('art-talle').value;
        body.material = document.getElementById('art-material').value;
    }

    const inputImagen = document.getElementById('art-imagen');
    if (inputImagen && inputImagen.files[0]) {
        body.imagen = await leerImagenBase64(inputImagen.files[0]);
    }

    const url = codigo ? `${API_ARTICULOS}/${codigo}` : API_ARTICULOS;
    const method = codigo ? 'PUT' : 'POST';

    const res = await fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    });

    if (!res.ok) {
        const err = await res.json();
        return mostrarAlerta(err.error || 'Error al guardar artículo', 'error');
    }

    mostrarAlerta(codigo ? 'Artículo actualizado' : 'Artículo creado');
    await cargarArticulos();
    irAListar('articulos');
}

function editarArticulo(codigo) {
    const art = articulosCache.find(a => a.codigo === codigo);
    document.getElementById('art-codigo').value = art.codigo;
    document.getElementById('art-tipo').value = art.tipo;
    document.getElementById('art-tipo').disabled = true;
    actualizarCamposTipo();

    document.getElementById('art-nombre').value = art.nombre;
    document.getElementById('art-precio').value = art.precio;
    document.getElementById('art-categoria').value = art.categoria ? art.categoria.codigo : '';

    if (art.tipo === 'ALIMENTICIO') document.getElementById('art-fecha').value = art.fechaCaducidad;
    if (art.tipo === 'ELECTRONICO') document.getElementById('art-garantia').value = art.garantiaMeses;
    if (art.tipo === 'LIMPIEZA') document.getElementById('art-volumen').value = art.volumenLitros;
    if (art.tipo === 'TEXTIL') {
        document.getElementById('art-talle').value = art.talle;
        document.getElementById('art-material').value = art.material;
    }

    document.getElementById('titulo-form-art').textContent = 'Modificar Artículo';
    document.getElementById('vista-listar-articulos').classList.add('oculto');
    document.getElementById('vista-form-articulo').classList.remove('oculto');
}

function resetFormArticulo() {
    document.getElementById('form-articulo').reset();
    document.getElementById('art-codigo').value = '';
    document.getElementById('art-tipo').disabled = false;
    actualizarCamposTipo();
    document.getElementById('titulo-form-art').textContent = 'Nuevo Artículo';
}

async function eliminarArticulo(codigo) {
    if (!confirm('¿Eliminar este artículo?')) return;
    const res = await fetch(`${API_ARTICULOS}/${codigo}`, { method: 'DELETE' });
    if (!res.ok) return mostrarAlerta('No se pudo eliminar el artículo', 'error');
    mostrarAlerta('Artículo eliminado');
    cargarArticulos();
}