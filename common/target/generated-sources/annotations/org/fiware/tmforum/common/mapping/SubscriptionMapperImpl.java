package org.fiware.tmforum.common.mapping;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.Generated;
import javax.inject.Named;
import javax.inject.Singleton;
import org.fiware.ngsi.model.EndpointVO;
import org.fiware.ngsi.model.EntityInfoVO;
import org.fiware.ngsi.model.KeyValuePairVO;
import org.fiware.ngsi.model.NotificationParamsVO;
import org.fiware.ngsi.model.SubscriptionVO;
import org.fiware.tmforum.common.domain.subscription.Endpoint;
import org.fiware.tmforum.common.domain.subscription.EntityInfo;
import org.fiware.tmforum.common.domain.subscription.KeyValuePair;
import org.fiware.tmforum.common.domain.subscription.NotificationParams;
import org.fiware.tmforum.common.domain.subscription.Subscription;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-04T19:00:50+0000",
    comments = "version: 1.4.2.Final, compiler: javac, environment: Java 17.0.16 (Eclipse Adoptium)"
)
@Singleton
@Named
public class SubscriptionMapperImpl implements SubscriptionMapper {

    @Override
    public SubscriptionVO map(Subscription subscription) {
        if ( subscription == null ) {
            return null;
        }

        SubscriptionVO subscriptionVO = new SubscriptionVO();

        subscriptionVO.setEntities( entityInfoListToEntityInfoVOList( subscription.getEntities() ) );
        subscriptionVO.setName( subscription.getName() );
        subscriptionVO.setDescription( subscription.getDescription() );
        Set<String> set = subscription.getWatchedAttributes();
        if ( set != null ) {
            subscriptionVO.setWatchedAttributes( new HashSet<String>( set ) );
        }
        subscriptionVO.setQ( subscription.getQ() );
        subscriptionVO.setId( subscription.getId() );
        subscriptionVO.setType( mapType( subscription.getType() ) );
        subscriptionVO.setNotification( map( subscription.getNotification() ) );

        return subscriptionVO;
    }

    @Override
    public Subscription map(SubscriptionVO subscriptionVO) {
        if ( subscriptionVO == null ) {
            return null;
        }

        Subscription subscription = new Subscription();

        subscription.setId( subscriptionVO.getId() );
        subscription.setQ( subscriptionVO.getQ() );
        subscription.setNotification( notificationParamsVOToNotificationParams( subscriptionVO.getNotification() ) );
        subscription.setEntities( entityInfoVOListToEntityInfoList( subscriptionVO.getEntities() ) );
        subscription.setName( subscriptionVO.getName() );
        subscription.setDescription( subscriptionVO.getDescription() );
        Set<String> set = subscriptionVO.getWatchedAttributes();
        if ( set != null ) {
            subscription.setWatchedAttributes( new HashSet<String>( set ) );
        }

        return subscription;
    }

    @Override
    public NotificationParamsVO map(NotificationParams notificationParams) {
        if ( notificationParams == null ) {
            return null;
        }

        NotificationParamsVO notificationParamsVO = new NotificationParamsVO();

        notificationParamsVO.setAttributes( emptySetToNull( notificationParams.getAttributes() ) );
        notificationParamsVO.setFormat( notificationParams.getFormat() );
        notificationParamsVO.setEndpoint( endpointToEndpointVO( notificationParams.getEndpoint() ) );

        return notificationParamsVO;
    }

    @Override
    public KeyValuePair map(KeyValuePairVO keyValuePairVO) {
        if ( keyValuePairVO == null ) {
            return null;
        }

        KeyValuePair keyValuePair = new KeyValuePair();

        keyValuePair.setPairKey( keyValuePairVO.getKey() );
        keyValuePair.setValue( keyValuePairVO.getValue() );

        return keyValuePair;
    }

    @Override
    public KeyValuePairVO map(KeyValuePair keyValuePair) {
        if ( keyValuePair == null ) {
            return null;
        }

        KeyValuePairVO keyValuePairVO = new KeyValuePairVO();

        keyValuePairVO.setKey( keyValuePair.getPairKey() );
        keyValuePairVO.setValue( keyValuePair.getValue() );

        return keyValuePairVO;
    }

    protected EntityInfoVO entityInfoToEntityInfoVO(EntityInfo entityInfo) {
        if ( entityInfo == null ) {
            return null;
        }

        EntityInfoVO entityInfoVO = new EntityInfoVO();

        entityInfoVO.setId( entityInfo.getId() );
        entityInfoVO.setType( entityInfo.getType() );
        entityInfoVO.setIdPattern( entityInfo.getIdPattern() );

        return entityInfoVO;
    }

    protected List<EntityInfoVO> entityInfoListToEntityInfoVOList(List<EntityInfo> list) {
        if ( list == null ) {
            return null;
        }

        List<EntityInfoVO> list1 = new ArrayList<EntityInfoVO>( list.size() );
        for ( EntityInfo entityInfo : list ) {
            list1.add( entityInfoToEntityInfoVO( entityInfo ) );
        }

        return list1;
    }

    protected List<KeyValuePair> keyValuePairVOListToKeyValuePairList(List<KeyValuePairVO> list) {
        if ( list == null ) {
            return null;
        }

        List<KeyValuePair> list1 = new ArrayList<KeyValuePair>( list.size() );
        for ( KeyValuePairVO keyValuePairVO : list ) {
            list1.add( map( keyValuePairVO ) );
        }

        return list1;
    }

    protected Endpoint endpointVOToEndpoint(EndpointVO endpointVO) {
        if ( endpointVO == null ) {
            return null;
        }

        Endpoint endpoint = new Endpoint();

        endpoint.setUri( endpointVO.getUri() );
        if ( endpointVO.getAccept() != null ) {
            endpoint.setAccept( endpointVO.getAccept().name() );
        }
        endpoint.setReceiverInfo( keyValuePairVOListToKeyValuePairList( endpointVO.getReceiverInfo() ) );

        return endpoint;
    }

    protected NotificationParams notificationParamsVOToNotificationParams(NotificationParamsVO notificationParamsVO) {
        if ( notificationParamsVO == null ) {
            return null;
        }

        NotificationParams notificationParams = new NotificationParams();

        Set<String> set = notificationParamsVO.getAttributes();
        if ( set != null ) {
            notificationParams.setAttributes( new HashSet<String>( set ) );
        }
        notificationParams.setFormat( notificationParamsVO.getFormat() );
        notificationParams.setEndpoint( endpointVOToEndpoint( notificationParamsVO.getEndpoint() ) );

        return notificationParams;
    }

    protected EntityInfo entityInfoVOToEntityInfo(EntityInfoVO entityInfoVO) {
        if ( entityInfoVO == null ) {
            return null;
        }

        EntityInfo entityInfo = new EntityInfo();

        entityInfo.setType( entityInfoVO.getType() );
        entityInfo.setId( entityInfoVO.getId() );
        entityInfo.setIdPattern( entityInfoVO.getIdPattern() );

        return entityInfo;
    }

    protected List<EntityInfo> entityInfoVOListToEntityInfoList(List<EntityInfoVO> list) {
        if ( list == null ) {
            return null;
        }

        List<EntityInfo> list1 = new ArrayList<EntityInfo>( list.size() );
        for ( EntityInfoVO entityInfoVO : list ) {
            list1.add( entityInfoVOToEntityInfo( entityInfoVO ) );
        }

        return list1;
    }

    protected List<KeyValuePairVO> keyValuePairListToKeyValuePairVOList(List<KeyValuePair> list) {
        if ( list == null ) {
            return null;
        }

        List<KeyValuePairVO> list1 = new ArrayList<KeyValuePairVO>( list.size() );
        for ( KeyValuePair keyValuePair : list ) {
            list1.add( map( keyValuePair ) );
        }

        return list1;
    }

    protected EndpointVO endpointToEndpointVO(Endpoint endpoint) {
        if ( endpoint == null ) {
            return null;
        }

        EndpointVO endpointVO = new EndpointVO();

        endpointVO.setUri( endpoint.getUri() );
        endpointVO.setAccept( mapAccept( endpoint.getAccept() ) );
        endpointVO.setReceiverInfo( keyValuePairListToKeyValuePairVOList( endpoint.getReceiverInfo() ) );

        return endpointVO;
    }
}
