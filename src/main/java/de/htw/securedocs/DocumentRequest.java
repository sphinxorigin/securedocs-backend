package de.htw.securedocs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Eingabe für POST /documents. Die ID vergibt die Datenbank, nicht der Client.
public record DocumentRequest(
    @NotBlank @Size(max = 255) String filename,
    @Size(max = 1000) String description
) {
}
