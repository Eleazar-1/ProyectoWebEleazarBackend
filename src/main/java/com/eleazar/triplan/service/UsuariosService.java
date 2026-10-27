package com.eleazar.triplan.service;
import java.util.ArrayList;
import java.util.List;

import com.eleazar.triplan.dto.Usuario;

public class UsuariosService {
    List<Usuario> usuariosRepository = new ArrayList<>();

    public Usuario getByNombre(String nombre){
        for (Usuario u : usuariosRepository) {
            if (u.getNombre().equalsIgnoreCase(nombre)) {
                return u;
            }
        }
        return null;
    }

    public List<Usuario> getAllUsuarios(){
        return usuariosRepository;
    }

    public void crearUsuario(Usuario usuario){
        usuariosRepository.add(usuario);
    }

    public Usuario updateUsuario(String nombreUsuario, Usuario usuario){
        Usuario toUpdate = null;
        for (Usuario u : usuariosRepository) {
            if (u.getNombre().equalsIgnoreCase(nombreUsuario)) {
                toUpdate = u;
                break;
            }
        }

        if (toUpdate != null) {
            toUpdate.setAvatar(usuario.getAvatar());
            toUpdate.setEmail(usuario.getEmail());
            toUpdate.setFechaRegistro(usuario.getFechaRegistro());
            toUpdate.setNombre(usuario.getNombre());
            toUpdate.setPassword(usuario.getPassword());
            return toUpdate;
        }else{
            //Error de usuario no econtrado (por nombre)
            return null;
        }
    }

    public void deleteUsuario(String nombreUsuario){
        Usuario toDelete = null;
        for (Usuario u : usuariosRepository) {
            if (u.getNombre().equalsIgnoreCase(nombreUsuario)) {
               toDelete = u;
               break; 
            }
        }

        if (toDelete != null) {
            usuariosRepository.remove(toDelete);
        }{
            throw new RuntimeException("Usuario no econtrado");
        }
    }
}
