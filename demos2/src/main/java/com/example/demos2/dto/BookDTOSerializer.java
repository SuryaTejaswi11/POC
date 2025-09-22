package com.example.demos2.dto;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;

public class BookDTOSerializer extends JsonSerializer<BookDTO> {
    @Override
    public void serialize(BookDTO value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeStartObject();
        gen.writeNumberField("book_id", value.getId());
        gen.writeStringField("book_title", value.getTitle());
        gen.writeStringField("written_by", value.getAuthor());
        gen.writeEndObject();
    }
}