package com.maxi.gestortorneos.service;

import com.maxi.gestortorneos.dto.EquipoResponse;
import com.maxi.gestortorneos.exception.ConflictoException;
import com.maxi.gestortorneos.exception.OperacionNoPermitidaException;
import com.maxi.gestortorneos.exception.RecursoNoEncontradoException;
import com.maxi.gestortorneos.logo.AlmacenLogos;
import com.maxi.gestortorneos.logo.LogoProcesado;
import com.maxi.gestortorneos.logo.ProcesadorLogos;
import com.maxi.gestortorneos.model.Equipo;
import com.maxi.gestortorneos.model.Usuario;
import com.maxi.gestortorneos.repository.EquipoRepository;
import com.maxi.gestortorneos.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProcesadorLogos procesadorLogos;
    private final AlmacenLogos almacenLogos;

    public EquipoService(EquipoRepository equipoRepository,
                         UsuarioRepository usuarioRepository,
                         ProcesadorLogos procesadorLogos,
                         AlmacenLogos almacenLogos) {
        this.equipoRepository = equipoRepository;
        this.usuarioRepository = usuarioRepository;
        this.procesadorLogos = procesadorLogos;
        this.almacenLogos = almacenLogos;
    }

    @Transactional
    public EquipoResponse crear(String nombre, String tag, Long capitanId) {
        Usuario capitan = usuarioRepository.findById(capitanId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con id " + capitanId));

        if (equipoRepository.existsByNombre(nombre)) {
            throw new ConflictoException("Ya existe un equipo con el nombre " + nombre);
        }
        if (equipoRepository.existsByTag(tag)) {
            throw new ConflictoException("Ya existe un equipo con el tag " + tag);
        }

        Equipo equipo = equipoRepository.save(new Equipo(nombre, tag, capitan));
        return EquipoResponse.desde(equipo);
    }

    @Transactional(readOnly = true)
    public List<EquipoResponse> listar() {
        return equipoRepository.findAll().stream()
                .map(EquipoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipoResponse buscarPorId(Long id) {
        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un equipo con id " + id));
        return EquipoResponse.desde(equipo);
    }

    @Transactional(readOnly = true)
    public EquipoResponse buscarPorTag(String tag) {
        Equipo equipo = equipoRepository.findByTag(tag)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un equipo con el tag " + tag));
        return EquipoResponse.desde(equipo);
    }

    @Transactional(readOnly = true)
    public List<EquipoResponse> deCapitan(Long capitanId) {
        return equipoRepository.findByCapitanId(capitanId).stream()
                .map(EquipoResponse::desde)
                .toList();
    }

    /**
     * Orden importante: primero se procesa (si la imagen no vale, no se toca nada),
     * después se guarda la nueva y, solo al final, se borra la anterior.
     */
    @Transactional
    public EquipoResponse ponerLogo(Long equipoId, byte[] archivo, Long solicitanteId) {
        Equipo equipo = buscarComoCapitan(equipoId, solicitanteId);

        LogoProcesado procesado = procesadorLogos.procesar(archivo);
        String anterior = equipo.getLogo();
        equipo.ponerLogo(almacenLogos.guardar(procesado.png()), procesado.tono());

        if (anterior != null) {
            almacenLogos.borrar(anterior);
        }
        return EquipoResponse.desde(equipo);
    }

    @Transactional
    public void quitarLogo(Long equipoId, Long solicitanteId) {
        Equipo equipo = buscarComoCapitan(equipoId, solicitanteId);
        String anterior = equipo.getLogo();
        if (anterior != null) {
            equipo.quitarLogo();
            almacenLogos.borrar(anterior);
        }
    }

    @Transactional(readOnly = true)
    public byte[] logo(Long equipoId) {
        Equipo equipo = buscarEquipo(equipoId);
        if (equipo.getLogo() == null) {
            throw new RecursoNoEncontradoException("Este equipo no tiene logo");
        }
        return almacenLogos.leer(equipo.getLogo());
    }

    private Equipo buscarEquipo(Long equipoId) {
        return equipoRepository.findById(equipoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un equipo con id " + equipoId));
    }

    private Equipo buscarComoCapitan(Long equipoId, Long solicitanteId) {
        Equipo equipo = buscarEquipo(equipoId);
        if (!equipo.esCapitan(solicitanteId)) {
            throw new OperacionNoPermitidaException("Solo el capitán del equipo puede cambiar su logo");
        }
        return equipo;
    }
}
