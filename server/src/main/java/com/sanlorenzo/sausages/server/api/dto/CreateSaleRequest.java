package com.sanlorenzo.sausages.server.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateSaleRequest(@NotEmpty @Valid List<CreateSaleLineRequest> lines, String notes) {}
