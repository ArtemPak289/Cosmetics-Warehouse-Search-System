package com.cosmetics.warehouse.startup;

import com.cosmetics.warehouse.controller.ControllerFactory;
import com.cosmetics.warehouse.controller.CosmeticController;
import com.cosmetics.warehouse.dao.CosmeticProductDao;
import com.cosmetics.warehouse.dao.DaoException;
import com.cosmetics.warehouse.dao.DaoFactory;
import com.cosmetics.warehouse.dao.FileCosmeticProductDao;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.service.CosmeticServiceImpl;
import com.cosmetics.warehouse.service.ServiceFactory;
import com.cosmetics.warehouse.view.ConsoleView;
import com.cosmetics.warehouse.view.ViewFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Concrete startup initializer wiring the DAO, Service, Controller, and View layers.
 */
public final class WarehouseInitializer implements ApplicationInitializer {

    @Override
    public void init(String[] args) throws DaoException {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            Path customPath = Path.of(args[0].trim());
            if (!Files.isRegularFile(customPath) || !Files.isReadable(customPath)) {
                throw new DaoException("Inventory file does not exist or is not readable: " + customPath);
            }
            CosmeticProductDao<CosmeticProduct> fileDao = FileCosmeticProductDao.fromFile(customPath);
            fileDao.findAll();
            DaoFactory.init(Map.of(CosmeticProduct.class, fileDao));
        } else {
            DaoFactory.initDefault();
        }

        ServiceFactory.init(new CosmeticServiceImpl());
        ControllerFactory.init(new CosmeticController());
        ViewFactory.init(new ConsoleView(ControllerFactory.getInstance().getController(), System.in, System.out));
    }
}
