package cl.ext_flores_galvez.album.service;

import cl.ext_flores_galvez.album.exception.BusinessException;
import cl.ext_flores_galvez.album.exception.ResourceNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Servicio para validar, almacenar y servir de forma segura las fotos opcionales de las laminas.
 */
@Service
public class FileStorageService {

    private static final Set<String> CONTENT_TYPES_PERMITIDOS = Set.of(
        "image/jpeg",
        "image/png",
        "image/webp"
    );

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(
        ".jpg",
        ".jpeg",
        ".png",
        ".webp"
    );

    private final Path uploadDir;

    public FileStorageService(@Value("${app.storage.upload-dir:./uploads/laminas}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    /**
     * Valida y guarda una foto subida para una lamina.
     *
     * @param laminaId identificador de la lamina
     * @param file archivo recibido por {@code multipart/form-data}
     * @return nombre de archivo unico generado en disco
     */
    public String guardarFoto(Long laminaId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Debe seleccionar un archivo de imagen valido");
        }

        String contentType = file.getContentType();
        if (contentType == null || !CONTENT_TYPES_PERMITIDOS.contains(contentType.toLowerCase())) {
            throw new BusinessException("Formato de imagen no permitido. Solo se aceptan JPG, PNG o WEBP");
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        String extension = extraerExtensionSegura(originalName);

        try {
            Files.createDirectories(uploadDir);
            String filename = "lamina-" + laminaId + "-" + UUID.randomUUID().toString().substring(0, 8) + extension;
            Path target = uploadDir.resolve(filename).normalize();

            // Previene ataques de path traversal verificando que permanezca en uploadDir
            if (!target.startsWith(uploadDir)) {
                throw new BusinessException("Ruta de almacenamiento invalida");
            }

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return filename;
        } catch (IOException ex) {
            throw new BusinessException("No se pudo guardar la imagen en el servidor");
        }
    }

    /**
     * Carga una foto almacenada como recurso descargable.
     *
     * @param filename nombre de archivo guardado en la entidad {@code Lamina}
     * @return recurso listo para devolver por HTTP
     */
    public Resource cargarFoto(String filename) {
        try {
            Path filePath = uploadDir.resolve(filename).normalize();
            if (!filePath.startsWith(uploadDir)) {
                throw new BusinessException("Nombre de archivo invalido");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("La foto solicitada no se encuentra en el servidor");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("No se pudo leer la foto solicitada");
        }
    }

    private String extraerExtensionSegura(String originalName) {
        int dot = originalName.lastIndexOf('.');
        String ext = (dot >= 0) ? originalName.substring(dot).toLowerCase() : "";
        if (!EXTENSIONES_PERMITIDAS.contains(ext)) {
            throw new BusinessException("Extension de archivo no permitida. Use .jpg, .jpeg, .png o .webp");
        }
        return ext;
    }
}
