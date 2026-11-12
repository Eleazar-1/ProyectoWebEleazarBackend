package com.eleazar.triplan.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eleazar.triplan.dto.Viaje;
import com.eleazar.triplan.repository.ViajeRepository;

@Service 
public class ViajesService {
    
    //List<Viaje> viajeRepository = new ArrayList<>();
    @Autowired
    ViajeRepository viajeRepository;

    public Viaje getByNombre(String nombre){
        for (Viaje viaje : viajeRepository) {
            if (viaje.getNombre().equalsIgnoreCase(nombre)) {
                return viaje;
            }
        }
        return null;
    }

    public Viaje getByUserAndName(String userEmail, String name){

        // 1- validar usuario 
        // 2- recoger el id de usuario
        //3- llamar al repository findByCreadorIdAndNombre
        //4- retornar ese viaje
        return  null;
    }

    public void crearViaje(Viaje viaje) {
        if(viajeRepository.size()<11) {
            viajeRepository.add(viaje);
        } else{ 
            throw new RuntimeException("No hay espacio");
        }
    }

    //Obtener todos los viajes - Eliminar
    public List<Viaje> getAllViajes(){
        return viajeRepository;
    }
    //Metodo crear Viaje por Creador

    //Actualizar un viaje existente
    public Viaje updateViaje(String nombreViaje, Viaje viaje) {
        // Busqueda del viaje
        Viaje toUpdate = null;
        for (Viaje v : viajeRepository) {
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
        for (Viaje v : viajeRepository) {
            if (v.getNombre().equalsIgnoreCase(nombreViaje)) {
                toDelete = v;
                break;
            }
        }
        if (toDelete != null) {
            viajeRepository.remove(toDelete);
        } else {
            throw new RuntimeException("Viaje no encontrado");
        }
    }
}
