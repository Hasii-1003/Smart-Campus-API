package com.smartcampus;

import com.smartcampus.api.DiscoveryResource;
import com.smartcampus.api.SensorResource;
import com.smartcampus.api.SensorRoomResource;
import com.smartcampus.exception.LinkedResourceNotFoundExceptionMapper;
import com.smartcampus.exception.RoomNotEmptyExceptionMapper;
import com.smartcampus.exception.SensorUnavailableExceptionMapper;
import com.smartcampus.exception.ThrowableExceptionMapper;
import com.smartcampus.filter.RequestResponseLoggingFilter;
import com.smartcampus.store.CampusDataStore;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import javax.inject.Singleton;
import java.util.logging.Logger;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/api/v1")
public class RestApplication extends ResourceConfig {

    private static final Logger LOG = Logger.getLogger(RestApplication.class.getName());

    public RestApplication() {
        LOG.info("Bootstrapping Smart Campus JAX-RS application");

        // Register the binder so HK2 can inject CampusDataStore
        register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(CampusDataStore.class)
                    .to(CampusDataStore.class)
                    .in(Singleton.class);
            }
        });

        register(JacksonFeature.class);
        register(RequestResponseLoggingFilter.class);
        register(RoomNotEmptyExceptionMapper.class);
        register(LinkedResourceNotFoundExceptionMapper.class);
        register(SensorUnavailableExceptionMapper.class);
        register(ThrowableExceptionMapper.class);
        register(DiscoveryResource.class);
        register(SensorRoomResource.class);
        register(SensorResource.class);

        LOG.config("Registered resources, providers, and in-memory store");
    }
}