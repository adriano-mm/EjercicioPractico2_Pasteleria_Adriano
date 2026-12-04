package com.Caso02.pasteleria.repository;

import com.Caso02.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostreRepository extends JpaRepository<Postre, Integer> {

    List<Postre> findByCategoriaPostre_IdCategoriaAndActivoTrueOrderByNombreAsc(
            Integer idCategoria
    );

    @Query("""
           SELECT p FROM Postre p
           WHERE p.existencias > 0
           AND p.precio BETWEEN :precioMinimo AND :precioMaximo
           """)
    List<Postre> buscarPorRangoPrecio(
            @Param("precioMinimo") BigDecimal precioMinimo,
            @Param("precioMaximo") BigDecimal precioMaximo
    );

    @Query(value = """
           SELECT
               p.nombre AS nombre,
               SUM(dp.cantidad) AS unidades_vendidas,
               SUM(dp.cantidad * dp.precio_historico) AS monto_total
           FROM postre p
           INNER JOIN detalle_pedido dp
               ON p.id_postre = dp.id_postre
           INNER JOIN pedido pe
               ON dp.id_pedido = pe.id_pedido
           WHERE pe.estado = 'Pagado'
           GROUP BY p.id_postre, p.nombre
           ORDER BY monto_total DESC
           """, nativeQuery = true)
    List<Object[]> obtenerReporteVentasPorPostre();
    List<Postre> findByActivoTrue();
}