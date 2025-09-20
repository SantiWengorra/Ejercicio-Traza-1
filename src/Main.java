import entidades.*;
import repositorios.InMemoryRepository;

import java.time.LocalTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        InMemoryRepository<Empresa> repositorioEmpresas = new InMemoryRepository<>();
        System.out.println("===== INICIO DE PRUEBAS DEL SISTEMA =====");

        Pais argentina = Pais.builder().nombre("Argentina").build();

        Provincia mendoza = Provincia.builder()
                .id(1L)
                .nombre("Mendoza")
                .pais(argentina)
                .build();

        Localidad guaymallen = Localidad.builder()
                .id(1L)
                .nombre("Guaymallén")
                .provincia(mendoza)
                .build();

        Domicilio domicilio1 = Domicilio.builder()
                .id(1L)
                .calle("Calle Los Andes")
                .numero(123)
                .cp(5500)
                .piso(1)
                .nroDpto(1)
                .localidad(guaymallen)
                .build();

        Localidad godoyCruz = Localidad.builder()
                .id(2L)
                .nombre("Godoy Cruz")
                .provincia(mendoza)
                .build();

        Domicilio domicilio2 = Domicilio.builder()
                .id(2L)
                .calle("Calle San Martín")
                .numero(456)
                .cp(5505)
                .piso(2)
                .nroDpto(3)
                .localidad(godoyCruz)
                .build();

        Provincia tunuyanProv = Provincia.builder()
                .id(2L)
                .nombre("Tunuyán")
                .pais(argentina)
                .build();

        Localidad tunuyan = Localidad.builder()
                .id(3L)
                .nombre("Tunuyán Capital")
                .provincia(tunuyanProv)
                .build();

        Domicilio domicilio3 = Domicilio.builder()
                .id(3L)
                .calle("Calle La Vendimia")
                .numero(789)
                .cp(5610)
                .piso(3)
                .nroDpto(2)
                .localidad(tunuyan)
                .build();

        Localidad valleUco = Localidad.builder()
                .id(4L)
                .nombre("Valle de Uco")
                .provincia(tunuyanProv)
                .build();

        Domicilio domicilio4 = Domicilio.builder()
                .id(4L)
                .calle("Calle del Sol")
                .numero(101)
                .cp(5615)
                .piso(1)
                .nroDpto(1)
                .localidad(valleUco)
                .build();

        Sucursal sucursal1 = Sucursal.builder()
                .id(1L)
                .nombre("Sucursal Guaymallén Centro")
                .horarioApertura(LocalTime.of(8, 30))
                .horarioCierre(LocalTime.of(17, 30))
                .esCasaMatriz(true)
                .domicilio(domicilio1)
                .build();

        Sucursal sucursal2 = Sucursal.builder()
                .id(2L)
                .nombre("Sucursal Godoy Cruz")
                .horarioApertura(LocalTime.of(9, 0))
                .horarioCierre(LocalTime.of(18, 0))
                .esCasaMatriz(false)
                .domicilio(domicilio2)
                .build();

        Sucursal sucursal3 = Sucursal.builder()
                .id(3L)
                .nombre("Sucursal Tunuyán Capital")
                .horarioApertura(LocalTime.of(9, 0))
                .horarioCierre(LocalTime.of(19, 0))
                .esCasaMatriz(true)
                .domicilio(domicilio3)
                .build();

        Sucursal sucursal4 = Sucursal.builder()
                .id(4L)
                .nombre("Sucursal Valle de Uco")
                .horarioApertura(LocalTime.of(10, 0))
                .horarioCierre(LocalTime.of(20, 0))
                .esCasaMatriz(false)
                .domicilio(domicilio4)
                .build();

        Empresa empresa1 = Empresa.builder()
                .nombre("Bodega Los Andes")
                .razonSocial("Bodega Los Andes S.A.")
                .cuil(20345678001L)
                .sucursales(new HashSet<>(Set.of(sucursal1, sucursal2)))
                .build();

        Empresa empresa2 = Empresa.builder()
                .nombre("Bodega Valle de Uco")
                .razonSocial("Bodega Valle de Uco SRL")
                .cuil(27345678902L)
                .sucursales(new HashSet<>(Set.of(sucursal3, sucursal4)))
                .build();

        sucursal1.setEmpresa(empresa1);
        sucursal2.setEmpresa(empresa1);
        sucursal3.setEmpresa(empresa2);
        sucursal4.setEmpresa(empresa2);

        repositorioEmpresas.save(empresa1);
        repositorioEmpresas.save(empresa2);

        System.out.println("\n--- Empresas registradas ---");
        repositorioEmpresas.findAll().forEach(System.out::println);

        repositorioEmpresas.findById(1L)
                .ifPresent(e -> System.out.println("\nEmpresa encontrada por ID 1: " + e));

        List<Empresa> resultados = repositorioEmpresas.findByField("nombre", "Bodega Los Andes");
        System.out.println("\nCoincidencias con nombre 'Bodega Los Andes':");
        resultados.forEach(System.out::println);

        Empresa empresaActualizada = Empresa.builder()
                .id(1L)
                .nombre("Bodega Los Andes Premium")
                .razonSocial("Bodega Los Andes S.A. Renovada")
                .cuil(20345678001L)
                .sucursales(empresa1.getSucursales())
                .build();

        repositorioEmpresas.update(1L, empresaActualizada);
        repositorioEmpresas.findById(1L)
                .ifPresent(e -> System.out.println("\nEmpresa tras actualización: " + e));

        repositorioEmpresas.delete(1L);
        if (repositorioEmpresas.findById(1L).isEmpty()) {
            System.out.println("\nLa empresa con ID 1 ha sido eliminada.");
        }

        System.out.println("\n--- Empresas restantes ---");
        repositorioEmpresas.findAll().forEach(System.out::println);

        repositorioEmpresas.findById(2L).ifPresentOrElse(
                e -> {
                    System.out.println("\nSucursales de la empresa con ID 2:");
                    e.getSucursales().forEach(System.out::println);
                },
                () -> System.out.println("\nNo existe empresa con ID 2")
        );

        System.out.println("\n===== FIN DE PRUEBAS =====");
    }
}
