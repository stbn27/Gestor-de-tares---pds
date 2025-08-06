// Sistema de gestión de tareas colaborativo
// JavaScript para manejar la interfaz de usuario

document.addEventListener('DOMContentLoaded', function() {
    // Inicializar funcionalidades
    inicializarModales();
    inicializarFormularios();
    inicializarNotificaciones();

    console.log('Sistema de gestión de tareas inicializado');
});

// Funciones para modales
function abrirModalTablero() {
    const modal = document.getElementById('modalTablero');
    if (modal) {
        modal.classList.add('show');
        modal.style.display = 'flex';

        // Limpiar formulario
        const form = modal.querySelector('form');
        if (form) form.reset();

        // Enfocar primer campo
        const primerInput = modal.querySelector('input[type="text"]');
        if (primerInput) {
            setTimeout(() => primerInput.focus(), 100);
        }
    }
}

function abrirModalUsuario() {
    const modal = document.getElementById('modalUsuario');
    if (modal) {
        modal.classList.add('show');
        modal.style.display = 'flex';

        // Limpiar formulario
        const form = modal.querySelector('form');
        if (form) form.reset();

        // Enfocar primer campo
        const primerInput = modal.querySelector('input[type="text"]');
        if (primerInput) {
            setTimeout(() => primerInput.focus(), 100);
        }
    }
}

function abrirModalTarea() {
    const modal = document.getElementById('modalTarea');
    if (modal) {
        modal.classList.add('show');
        modal.style.display = 'flex';

        // Limpiar formulario
        const form = modal.querySelector('form');
        if (form) form.reset();

        // Establecer fecha mínima como ahora
        const fechaLimiteInput = modal.querySelector('input[type="datetime-local"]');
        if (fechaLimiteInput) {
            const ahora = new Date();
            // Formatear fecha para input datetime-local
            const year = ahora.getFullYear();
            const month = String(ahora.getMonth() + 1).padStart(2, '0');
            const day = String(ahora.getDate()).padStart(2, '0');
            const hours = String(ahora.getHours()).padStart(2, '0');
            const minutes = String(ahora.getMinutes()).padStart(2, '0');
            const fechaFormateada = `${year}-${month}-${day}T${hours}:${minutes}`;
            fechaLimiteInput.min = fechaFormateada;
        }

        // Enfocar primer campo
        const primerInput = modal.querySelector('input[type="text"]');
        if (primerInput) {
            setTimeout(() => primerInput.focus(), 100);
        }
    }
}

function cerrarModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.remove('show');
        setTimeout(() => {
            modal.style.display = 'none';
        }, 200);
    }
}

function inicializarModales() {
    // Cerrar modales al hacer clic en el fondo
    document.addEventListener('click', function(e) {
        if (e.target.classList.contains('modal')) {
            const modalId = e.target.id;
            cerrarModal(modalId);
        }
    });

    // Cerrar modales con ESC
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            const modalesAbiertos = document.querySelectorAll('.modal.show');
            modalesAbiertos.forEach(modal => {
                cerrarModal(modal.id);
            });
        }
    });

    // Manejar clics en botones de cerrar
    document.querySelectorAll('.close').forEach(closeBtn => {
        closeBtn.addEventListener('click', function() {
            const modal = this.closest('.modal');
            if (modal) {
                cerrarModal(modal.id);
            }
        });
    });
}

function inicializarFormularios() {
    // Validación en tiempo real para formularios
    const formularios = document.querySelectorAll('form');

    formularios.forEach(form => {
        const inputs = form.querySelectorAll('input[required], select[required], textarea[required]');

        inputs.forEach(input => {
            input.addEventListener('blur', function() {
                validarCampo(this);
            });

            input.addEventListener('input', function() {
                if (this.classList.contains('error')) {
                    validarCampo(this);
                }
            });
        });

        form.addEventListener('submit', function(e) {
            let esValido = true;

            inputs.forEach(input => {
                if (!validarCampo(input)) {
                    esValido = false;
                }
            });

            if (!esValido) {
                e.preventDefault();
                mostrarNotificacion('Por favor, corrija los errores en el formulario', 'error');
            }
        });
    });
}

function validarCampo(campo) {
    const valor = campo.value.trim();
    const esRequerido = campo.hasAttribute('required');
    const tipo = campo.type;

    // Limpiar errores previos
    campo.classList.remove('error');
    let mensajeError = campo.parentNode.querySelector('.error-message');
    if (mensajeError) {
        mensajeError.remove();
    }

    // Validar campo requerido
    if (esRequerido && !valor) {
        mostrarErrorCampo(campo, 'Este campo es obligatorio');
        return false;
    }

    // Validar email
    if (tipo === 'email' && valor) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(valor)) {
            mostrarErrorCampo(campo, 'Ingrese un email válido');
            return false;
        }
    }

    // Validar longitud mínima
    if (campo.hasAttribute('minlength')) {
        const minLength = parseInt(campo.getAttribute('minlength'));
        if (valor.length < minLength) {
            mostrarErrorCampo(campo, `Mínimo ${minLength} caracteres`);
            return false;
        }
    }

    // Validar longitud máxima
    if (campo.hasAttribute('maxlength')) {
        const maxLength = parseInt(campo.getAttribute('maxlength'));
        if (valor.length > maxLength) {
            mostrarErrorCampo(campo, `Máximo ${maxLength} caracteres`);
            return false;
        }
    }

    return true;
}

function mostrarErrorCampo(campo, mensaje) {
    campo.classList.add('error');

    const errorDiv = document.createElement('div');
    errorDiv.className = 'error-message';
    errorDiv.textContent = mensaje;
    errorDiv.style.color = 'var(--danger-color)';
    errorDiv.style.fontSize = '0.75rem';
    errorDiv.style.marginTop = '0.25rem';

    campo.parentNode.appendChild(errorDiv);
}

function inicializarNotificaciones() {
    // Auto-ocultar alertas después de 5 segundos
    const alertas = document.querySelectorAll('.alert');
    alertas.forEach(alerta => {
        setTimeout(() => {
            alerta.style.opacity = '0';
            setTimeout(() => {
                if (alerta.parentNode) {
                    alerta.parentNode.removeChild(alerta);
                }
            }, 300);
        }, 5000);
    });
}

function mostrarNotificacion(mensaje, tipo = 'success') {
    const contenedor = document.querySelector('main') || document.body;

    const notificacion = document.createElement('div');
    notificacion.className = `alert alert-${tipo}`;

    const icono = tipo === 'success' ? 'fas fa-check-circle' : 'fas fa-exclamation-circle';
    notificacion.innerHTML = `
        <i class="${icono}"></i>
        <span>${mensaje}</span>
    `;

    // Insertar al inicio del contenedor
    contenedor.insertBefore(notificacion, contenedor.firstChild);

    // Auto-ocultar después de 5 segundos
    setTimeout(() => {
        notificacion.style.opacity = '0';
        setTimeout(() => {
            if (notificacion.parentNode) {
                notificacion.parentNode.removeChild(notificacion);
            }
        }, 300);
    }, 5000);
}

// Funciones específicas para tareas
function asignarTarea(tareaId) {
    // Esta función se puede expandir para mostrar un modal de asignación
    console.log('Asignar tarea:', tareaId);
    // Por ahora, simplemente cerrar el menú
    document.querySelectorAll('.task-menu').forEach(menu => menu.remove());
}

function editarTarea(tareaId) {
    // Esta función se puede expandir para mostrar un modal de edición
    console.log('Editar tarea:', tareaId);
    // Por ahora, simplemente cerrar el menú
    document.querySelectorAll('.task-menu').forEach(menu => menu.remove());
}

function eliminarTarea(tareaId) {
    if (confirm('¿Está seguro de que desea eliminar esta tarea?')) {
        // Aquí se haría la petición al servidor
        console.log('Eliminar tarea:', tareaId);
        mostrarNotificacion('Funcionalidad de eliminación pendiente de implementar', 'warning');
    }
    // Cerrar el menú
    document.querySelectorAll('.task-menu').forEach(menu => menu.remove());
}

// Utilidades
function formatearFecha(fecha) {
    const opciones = {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    };
    return new Date(fecha).toLocaleDateString('es-ES', opciones);
}

function calcularDiasRestantes(fechaLimite) {
    const ahora = new Date();
    const limite = new Date(fechaLimite);
    const diferencia = limite - ahora;
    const dias = Math.ceil(diferencia / (1000 * 60 * 60 * 24));
    return dias;
}

// Animaciones y efectos visuales
function animarContador(elemento, valorFinal) {
    const valorInicial = 0;
    const duracion = 1000; // 1 segundo
    const incremento = valorFinal / (duracion / 16); // 60 FPS

    let valorActual = valorInicial;

    const intervalo = setInterval(() => {
        valorActual += incremento;
        if (valorActual >= valorFinal) {
            valorActual = valorFinal;
            clearInterval(intervalo);
        }
        elemento.textContent = Math.floor(valorActual);
    }, 16);
}

// Inicializar animaciones cuando sea necesario
function inicializarAnimaciones() {
    const contadores = document.querySelectorAll('[data-animate-counter]');
    contadores.forEach(contador => {
        const valorFinal = parseInt(contador.textContent);
        if (valorFinal > 0) {
            contador.textContent = '0';
            animarContador(contador, valorFinal);
        }
    });
}

// Funciones de accesibilidad
function manejarNavegacionTeclado() {
    document.addEventListener('keydown', function(e) {
        // Navegación con Tab en modales
        if (e.key === 'Tab') {
            const modalAbierto = document.querySelector('.modal.show');
            if (modalAbierto) {
                const elementosFocusables = modalAbierto.querySelectorAll(
                    'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
                );

                const primerElemento = elementosFocusables[0];
                const ultimoElemento = elementosFocusables[elementosFocusables.length - 1];

                if (e.shiftKey) {
                    if (document.activeElement === primerElemento) {
                        ultimoElemento.focus();
                        e.preventDefault();
                    }
                } else {
                    if (document.activeElement === ultimoElemento) {
                        primerElemento.focus();
                        e.preventDefault();
                    }
                }
            }
        }
    });
}

// Inicializar accesibilidad
manejarNavegacionTeclado();

// Función para detectar preferencias del usuario
function detectarPreferenciasUsuario() {
    // Detectar preferencia de movimiento reducido
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
        document.documentElement.style.setProperty('--animation-duration', '0.01ms');
    }

    // Detectar esquema de colores preferido
    if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
        // Se puede implementar tema oscuro en el futuro
        console.log('Usuario prefiere tema oscuro');
    }
}

// Inicializar preferencias
detectarPreferenciasUsuario();

// Exportar funciones globales para uso en HTML
window.abrirModalTablero = abrirModalTablero;
window.abrirModalUsuario = abrirModalUsuario;
window.abrirModalTarea = abrirModalTarea;
window.cerrarModal = cerrarModal;
window.asignarTarea = asignarTarea;
window.editarTarea = editarTarea;
window.eliminarTarea = eliminarTarea;
