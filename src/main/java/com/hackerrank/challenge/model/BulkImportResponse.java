package com.hackerrank.challenge.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class BulkImportResponse {

    private int created;
    private int updated;
    private int skipped;
    private List<ImportLineError> errors = new ArrayList<>();

    @Getter
    @Setter
    public static class ImportLineError {
        private int line;
        private String message;

        public ImportLineError(int line, String message) {
            this.line = line;
            this.message = message;
        }
    }
}
