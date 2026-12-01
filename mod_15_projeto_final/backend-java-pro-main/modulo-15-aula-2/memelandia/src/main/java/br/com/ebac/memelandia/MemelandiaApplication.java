package br.com.ebac.memelandia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

import br.com.ebac.memelandia.feign.ClientUsuario;
import br.com.ebac.memelandia.feign.ClientCategoria;

@EnableDiscoveryClient 
@EnableFeignClients(basePackageClasses = {
	ClientUsuario.class,
	ClientCategoria.class
	})
@SpringBootApplication
public class MemelandiaApplication {

	public static void main(String[] args) {
		SpringApplication.run(MemelandiaApplication.class, args);
	}

}
