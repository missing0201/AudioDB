package com.pm.personalaudioservice.dto.Signature;

public record SignatureRequestDTO(
                                  String primarySignature,
                                  float bassScore,
                                  float midsScore,
                                  float trebleScore,
                                  String description) {
}
