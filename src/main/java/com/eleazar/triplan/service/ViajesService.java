package com.eleazar.triplan.service;

import java.util.ArrayList;
import java.util.List;

import javax.management.RuntimeErrorException;

import org.springframework.stereotype.Service;

import com.eleazar.triplan.dto.Viaje;

@Service 
public class ViajesService {
    
    List<Viaje> viajesRepository = new ArrayList<>();

    public Viaje getByNombre(String nombre){
        for (Viaje viaje : viajesRepository) {
            if (viaje.getNombre().equalsIgnoreCase(nombre)) {
                return viaje;
            }
        }
        return null;
    }

    public void crearViaje(Viaje viaje) {
        if(viajesRepository.size()<11) {
            viajesRepository.add(viaje);
        } else{ 
            throw new RuntimeException("No hay espacio");
        }

    }

    //Obtener todos los viajes
    public List<Viaje> getAllViajes(){
        return viajesRepository;
    }

    //Actualizar un viaje existente
    public Viaje updateViaje(String nombreViaje, Viaje viaje) {
        // Busqueda del viaje
        Viaje toUpdate = null;
        for (Viaje v : viajesRepository) {
            if (v.getNombre().equalsIgnoreCase(nombreViaje)) {
                toUpdate = v;
                break;
            }
        }
        // Actualizacion de los datos del viaje
        if(toUpdate != null){
            toUpdate.setDestino(viaje.getDestino());
            toUpdate.setFechaInicio(viaje.getFechaInicio());
            toUpdate.setFechaFin(viaje.getFechaFin());
            toUpdate.setPresupuesto(viaje.getPresupuesto());
            toUpdate.setCreador(viaje.getCreador());
            return toUpdate;
        } else {
            // Error de viaje no encontrado (por nombre)
            return null;
        }
    }

    //Eliminar un viaje existente
    public void deleteViaje (String nombreViaje){
        Viaje toDelete = null;
        for (Viaje v : viajesRepository) {
            if (v.getNombre().equalsIgnoreCase(nombreViaje)) {
                toDelete = v;
                break;
            }
        }
        if (toDelete != null) {
            viajesRepository.remove(toDelete);
        } else {
            throw new RuntimeException("Viaje no encontrado");
        }
    }
}
