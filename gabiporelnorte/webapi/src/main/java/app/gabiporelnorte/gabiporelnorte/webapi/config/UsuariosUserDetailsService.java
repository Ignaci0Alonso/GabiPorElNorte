package app.gabiporelnorte.gabiporelnorte.webapi.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import app.gabiporelnorte.gabiporelnorte.business.shared.exception.NotFoundException;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.dto.UsuariosDto;
import app.gabiporelnorte.gabiporelnorte.business.usuarios.service.UsuariosService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuariosUserDetailsService implements UserDetailsService {

    private final UsuariosService service;

    // login = username o email. El principal siempre es el username
    @Override
    public UserDetails loadUserByUsername(String login) {
        try {
            UsuariosDto usuario = service.getUsuarioByLogin(login);
            return User.withUsername(usuario.getUsername())
                    .password(usuario.getPassword())
                    .roles(usuario.getRol().name())
                    .disabled(!usuario.getActivo())
                    .build();
        } catch (NotFoundException e) {
            throw new UsernameNotFoundException(login);
        }
    }
}
