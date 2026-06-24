package Veterinaria.FichasMedicas.Service;

import Veterinaria.FichasMedicas.DTO.FichaMedicaRequest;
import Veterinaria.FichasMedicas.Exception.FichaMedicaNoEncontradaException;
import Veterinaria.FichasMedicas.Model.FichaMedica;
import Veterinaria.FichasMedicas.Repository.FichaMedicaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Service
public class FichaMedicaService {

    private static final Logger log = LoggerFactory.getLogger(FichaMedicaService.class);

    @Autowired
    private FichaMedicaRepository fichaMedicaRepository;

    @Autowired
    @Qualifier("mascotaWebClient")
    private WebClient mascotaWebClient;

    @Autowired
    @Qualifier("consultaWebClient")
    private WebClient consultaWebClient;

    // Retorna todas las fichas médicas
    public List<FichaMedica> listarTodas() {
        log.info("Listando todas las fichas médicas");
        List<FichaMedica> fichas = fichaMedicaRepository.findAll();
        log.info("Total de fichas médicas: {}", fichas.size());
        return fichas;
    }

    // Busca una ficha por su ID propio
    public FichaMedica buscarPorId(Long id) {
        log.info("Buscando ficha médica con id: {}", id);
        return fichaMedicaRepository.findById(id).orElseThrow(() -> {
            log.warn("Ficha médica no encontrada con id: {}", id);
            return new FichaMedicaNoEncontradaException("Ficha médica no encontrada con id: " + id);
        });
    }

    // Busca la ficha médica de una mascota (relación 1-a-1)
    public FichaMedica buscarPorMascota(Long idMascota) {
        log.info("Buscando ficha médica de la mascota id: {}", idMascota);
        return fichaMedicaRepository.findByIdMascota(idMascota).orElseThrow(() -> {
            log.warn("No se encontró ficha médica para la mascota id: {}", idMascota);
            return new FichaMedicaNoEncontradaException("Ficha médica no encontrada para la mascota id: " + idMascota);
        });
    }

    // Crea una nueva ficha médica para una mascota
    public FichaMedica guardar(FichaMedicaRequest request) {
        log.info("Creando ficha médica para mascota id: {}", request.getIdMascota());

        // Verificar que no exista ya una ficha para esta mascota
        if (fichaMedicaRepository.existsByIdMascota(request.getIdMascota())) {
            log.warn("Ya existe una ficha médica para la mascota id: {}", request.getIdMascota());
            throw new IllegalArgumentException("Ya existe una ficha médica para la mascota id: " + request.getIdMascota());
        }

        // Verificar que la mascota existe en el microservicio Mascota
        verificarMascotaExiste(request.getIdMascota());

        // Si se especificó una consulta, verificar que existe
        if (request.getIdConsultaUltima() != null) {
            verificarConsultaExiste(request.getIdConsultaUltima());
        }

        FichaMedica ficha = new FichaMedica();
        ficha.setIdMascota(request.getIdMascota());
        ficha.setIdConsultaUltima(request.getIdConsultaUltima());
        ficha.setGrupoSanguineo(request.getGrupoSanguineo());
        ficha.setAlergias(request.getAlergias());
        ficha.setEnfermedadesCronicas(request.getEnfermedadesCronicas());
        ficha.setMedicamentosActuales(request.getMedicamentosActuales());
        ficha.setVacunas(request.getVacunas());
        ficha.setPesoActual(request.getPesoActual());
        ficha.setFechaUltimaActualizacion(request.getFechaUltimaActualizacion());
        ficha.setObservacionesGenerales(request.getObservacionesGenerales());

        FichaMedica guardada = fichaMedicaRepository.save(ficha);
        log.info("Ficha médica creada con id: {}", guardada.getId());
        return guardada;
    }

    // Actualiza una ficha médica existente
    public FichaMedica actualizar(Long id, FichaMedicaRequest request) {
        log.info("Actualizando ficha médica con id: {}", id);
        FichaMedica existente = buscarPorId(id);

        // Si se especificó una consulta, verificar que existe
        if (request.getIdConsultaUltima() != null) {
            verificarConsultaExiste(request.getIdConsultaUltima());
        }

        existente.setIdConsultaUltima(request.getIdConsultaUltima());
        existente.setGrupoSanguineo(request.getGrupoSanguineo());
        existente.setAlergias(request.getAlergias());
        existente.setEnfermedadesCronicas(request.getEnfermedadesCronicas());
        existente.setMedicamentosActuales(request.getMedicamentosActuales());
        existente.setVacunas(request.getVacunas());
        existente.setPesoActual(request.getPesoActual());
        existente.setFechaUltimaActualizacion(request.getFechaUltimaActualizacion());
        existente.setObservacionesGenerales(request.getObservacionesGenerales());

        FichaMedica actualizada = fichaMedicaRepository.save(existente);
        log.info("Ficha médica actualizada con id: {}", id);
        return actualizada;
    }

    // Elimina una ficha médica
    public void eliminar(Long id) {
        log.info("Eliminando ficha médica con id: {}", id);
        if (!fichaMedicaRepository.existsById(id)) {
            log.warn("No existe ficha médica con id: {}", id);
            throw new FichaMedicaNoEncontradaException("Ficha médica no encontrada con id: " + id);
        }
        fichaMedicaRepository.deleteById(id);
        log.info("Ficha médica con id: {} eliminada", id);
    }

    // Verifica que la mascota existe en el microservicio Mascota
    private void verificarMascotaExiste(Long idMascota) {
        try {
            mascotaWebClient.get()
                    .uri("/api/v1/mascotas/{id}", idMascota)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            log.info("Mascota con id {} verificada", idMascota);
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Mascota con id {} no existe", idMascota);
            throw new IllegalArgumentException("No existe la mascota con id: " + idMascota);
        } catch (Exception e) {
            log.error("Error al verificar mascota id {}: {}", idMascota, e.getMessage());
            log.warn("No se pudo verificar la mascota. Continuando sin validación remota.");
        }
    }

    // Verifica que la consulta existe en el microservicio Consultas
    private void verificarConsultaExiste(Long idConsulta) {
        try {
            consultaWebClient.get()
                    .uri("/api/v1/consultas/{id}", idConsulta)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            log.info("Consulta con id {} verificada", idConsulta);
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Consulta con id {} no existe", idConsulta);
            throw new IllegalArgumentException("No existe la consulta con id: " + idConsulta);
        } catch (Exception e) {
            log.error("Error al verificar consulta id {}: {}", idConsulta, e.getMessage());
            log.warn("No se pudo verificar la consulta. Continuando sin validación remota.");
        }
    }
}
