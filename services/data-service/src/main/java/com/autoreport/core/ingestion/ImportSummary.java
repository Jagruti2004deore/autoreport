package com.autoreport.core.ingestion;

import java.util.List;

public record ImportSummary(
        List<ParsedOrder> accepted,
        List<String> rowErrors,
        int dataRows,
        int identicalDuplicates,
        int changedDuplicates) {

    public int rejected() {
        return rowErrors.size();
    }

    public int duplicates() {
        return identicalDuplicates + changedDuplicates;
    }
}
