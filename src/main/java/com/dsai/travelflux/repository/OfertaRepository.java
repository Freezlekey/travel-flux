package com.dsai.travelflux.repository;

import com.dsai.travelflux.model.Oferta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {
    boolean existsByTiposDescanso_Id(Long tipoId);
    List<Oferta> findAllByHotel_Id(Long hotelId);
    List<Oferta> findAllByVuelo_Id(Long vueloId);
}
