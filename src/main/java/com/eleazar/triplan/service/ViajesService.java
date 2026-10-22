package com.eleazar.triplan.service;

import java.util.ArrayList;
import java.util.List;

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
}
