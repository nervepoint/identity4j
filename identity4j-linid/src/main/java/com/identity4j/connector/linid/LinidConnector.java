package com.identity4j.connector.linid;

import java.util.Set;

import com.identity4j.connector.AbstractConnector;
import com.identity4j.connector.ConnectorCapability;
import com.identity4j.connector.ConnectorConfigurationParameters;
import com.identity4j.connector.Media;
import com.identity4j.connector.OperationContext;
import com.identity4j.connector.ResultIterator;
import com.identity4j.connector.exception.ConnectorException;
import com.identity4j.connector.exception.InvalidLoginCredentialsException;
import com.identity4j.connector.exception.PrincipalNotFoundException;
import com.identity4j.connector.principal.Identity;
import com.identity4j.connector.principal.IdentityImpl;
import com.identity4j.connector.principal.Role;

import uk.co.bithatch.linid.Id;
import uk.co.bithatch.linid.IdDb;
import uk.co.bithatch.linid.Linid;

public class LinidConnector extends AbstractConnector<ConnectorConfigurationParameters> {
	
	private final static IdDb iddb = Linid.get();
	
    public LinidConnector() {
    }

	@Override
	public Set<ConnectorCapability> getCapabilities() {
		return Set.of(
				ConnectorCapability.identities
			);
	}

	@Override
	public Identity getIdentityByName(String name, boolean withGroups)
			throws PrincipalNotFoundException, ConnectorException {
		return iddb.idByName(name).map(this::idToIdentity).orElseThrow(() -> new PrincipalNotFoundException("No such user."));
	}

	@Override
	public Identity getIdentityByGuid(String guid) throws PrincipalNotFoundException, ConnectorException {
		return iddb.idByKey(guid).map(this::idToIdentity).orElseThrow(() -> new PrincipalNotFoundException("No such user."));
	}

	@Override
	public ResultIterator<Identity> allIdentities(OperationContext opContext) throws ConnectorException {
		var tag = opContext.getTag();
		var it = iddb.ids().iterator();
		return new ResultIterator<Identity>() {
			
			@Override
			public String tag() {
				return tag;
			}
			
			@Override
			public Identity next() {
				return idToIdentity(it.next());
			}
			
			@Override
			public boolean hasNext() {
				return it.hasNext();
			}
		};
	}

	protected Identity idToIdentity(Id next) {
		return new IdentityImpl(next.key(), next.getName()) { {
			next.email().ifPresent(e -> setAddress(Media.email, e));
			next.phone().ifPresent(p -> setAddress(Media.mobile, p));
			next.fullName().ifPresent(p -> setFullName(p));
		} };
	}

	@Override
	public ResultIterator<Role> allRoles(OperationContext opContext) throws ConnectorException {
		throw new UnsupportedOperationException("Not supported.");
	}

	@Override
	public boolean areCredentialsValid(Identity identity, char[] password)
			throws ConnectorException {
		return iddb.authenticate(identity.getPrincipalName(), password).isPresent();
	}

	@Override
	public boolean isOpen() {
		return true;
	}

	@Override
	public boolean isReadOnly() {
		return true;
	}

	@Override
	protected void onOpen(ConnectorConfigurationParameters parameters) throws ConnectorException {
	}

	@Override
	public Identity logon(String username, char[] password)
			throws PrincipalNotFoundException, InvalidLoginCredentialsException, ConnectorException {
		return iddb.authenticate(username, password).map(this::idToIdentity).orElseThrow(() -> new InvalidLoginCredentialsException("Invalid username or password."));
	}

}