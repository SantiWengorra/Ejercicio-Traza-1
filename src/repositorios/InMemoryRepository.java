package repositorios;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryRepository<T> {
    private final Map<Long, T> registros = new HashMap<>();
    private final AtomicLong contador = new AtomicLong(0);

    public T save(T entidad) {
        long nuevoId = contador.incrementAndGet();
        asignarId(entidad, nuevoId);
        registros.put(nuevoId, entidad);
        System.out.println(entidad.getClass().getSimpleName() + " guardado con id: " + nuevoId);
        return entidad;
    }

    public Optional<T> findById(Long id) {
        return Optional.ofNullable(registros.get(id));
    }

    public List<T> findAll() {
        return new ArrayList<>(registros.values());
    }

    public Optional<T> update(Long id, T reemplazo) {
        if (!registros.containsKey(id)) {
            return Optional.empty();
        }
        asignarId(reemplazo, id);
        registros.put(id, reemplazo);
        return Optional.of(reemplazo);
    }

    public Optional<T> delete(Long id) {
        return Optional.ofNullable(registros.remove(id));
    }

    public List<T> findByField(String nombreCampo, Object valorEsperado) {
        List<T> coincidencias = new ArrayList<>();
        for (T entidad : registros.values()) {
            Object valor = obtenerValorCampo(entidad, nombreCampo);
            if (Objects.equals(valor, valorEsperado)) {
                coincidencias.add(entidad);
            }
        }
        return coincidencias;
    }

    private void asignarId(T entidad, Long id) {
        try {
            Method metodoSet = entidad.getClass().getMethod("setId", Long.class);
            metodoSet.invoke(entidad, id);
        } catch (Exception e) {
            throw new IllegalStateException("Error al asignar el ID a la entidad", e);
        }
    }

    private Object obtenerValorCampo(T entidad, String nombreCampo) {
        try {
            Method metodoGet = entidad.getClass().getMethod("get" + capitalizar(nombreCampo));
            return metodoGet.invoke(entidad);
        } catch (Exception e) {
            return null;
        }
    }

    private String capitalizar(String texto) {
        return (texto == null || texto.isEmpty())
                ? texto
                : texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}
