package com.mabel.app.domain.port.out;

import com.mabel.app.domain.models.AccountModel;

import java.util.Map;

public interface AccountResultWriter {

    void write(Map<String, AccountModel> accounts);
}
