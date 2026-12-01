package com.identity4j.connector.waffle;

import java.util.Set;

import com.identity4j.connector.AbstractConnector;
import com.identity4j.connector.ConnectorCapability;
import com.identity4j.connector.ConnectorConfigurationParameters;
import com.identity4j.connector.OperationContext;
import com.identity4j.connector.ResultIterator;
import com.identity4j.connector.exception.ConnectorException;
import com.identity4j.connector.exception.InvalidLoginCredentialsException;
import com.identity4j.connector.exception.PrincipalNotFoundException;
import com.identity4j.connector.principal.Identity;
import com.identity4j.connector.principal.IdentityImpl;
import com.identity4j.connector.principal.Role;

import waffle.windows.auth.IWindowsAccount;
import waffle.windows.auth.IWindowsIdentity;
import waffle.windows.auth.impl.WindowsAuthProviderImpl;

public class WaffleConnector extends AbstractConnector<ConnectorConfigurationParameters> {

	private final WindowsAuthProviderImpl waffle;

	public WaffleConnector() {
		waffle = new WindowsAuthProviderImpl();
	}

	@Override
	public Set<ConnectorCapability> getCapabilities() {
		return Set.of();
	}

	@Override
	public Identity getIdentityByName(String name, boolean withGroups)
			throws PrincipalNotFoundException, ConnectorException {
		return windowsAccountToIdentity(waffle.lookupAccount(name));
	}

	@Override
	public ResultIterator<Identity> allIdentities(OperationContext opContext) throws ConnectorException {
		throw new UnsupportedOperationException("Not supported.");
	}

	@Override
	public ResultIterator<Role> allRoles(OperationContext opContext) throws ConnectorException {
		throw new UnsupportedOperationException("Not supported.");
	}

	@Override
	public boolean areCredentialsValid(Identity identity, char[] password) throws ConnectorException {
		try {
			waffle.logonUser(identity.getPrincipalName(), new String(password));
			return true;
		} catch (Exception w32e) {
			return false;
		}
	}

	@Override
	public Identity logon(String username, char[] password)
			throws PrincipalNotFoundException, InvalidLoginCredentialsException, ConnectorException {
		try {
			return windowsAccountToIdentity(waffle.logonUser(username, new String(password)));
		} catch (Exception w32e) {
			throw new InvalidLoginCredentialsException("Invalid username or password.");
		}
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

	private Identity windowsAccountToIdentity(IWindowsAccount lookupAccount) {
		return new IdentityImpl(lookupAccount.getSidString(), lookupAccount.getFqn()) {
			{
				setFullName(lookupAccount.getName());
			}
		};
	}

	private Identity windowsAccountToIdentity(IWindowsIdentity lookupAccount) {
		return new IdentityImpl(lookupAccount.getSidString(), lookupAccount.getFqn());
	}

}